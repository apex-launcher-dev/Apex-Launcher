/*
 * Apex Launcher (derivative of Zalith Launcher 2)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 * Additional Terms: see APEX_LICENSE.md (GPL-3.0 Section 7).
 *
 * Content-addressed wallpaper library & thumbnail caching adapted from
 * Cryogenic Launcher — created by RussoViller (https://github.com/RussoViller/Cryogenic-Launcher),
 * Copyright (C) 2026 RussoViller, under the GNU General Public License v3.0.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import com.movtery.zalithlauncher.path.GLOBAL_JSON
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.utils.image.isImageFile
import com.movtery.zalithlauncher.utils.video.isVideoFile
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import org.apache.commons.io.FileUtils
import java.io.File
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt

/** Reference to a deduplicated wallpaper stored in [ApexWallpaperLibrary]. */
@Serializable
data class WallpaperRef(
    val id: String,
    val video: Boolean
)

/** Saved launcher wallpaper + Liquid Glass styling preset. */
@Serializable
data class ApexWallpaperPreset(
    val id: String,
    val name: String,
    val wallpaper: WallpaperRef,
    val opacityPercent: Int = 45,
    val dimPercent: Int = 20,
    val blurPercent: Int = 20,
    val accentMode: String = AccentColorMode.MATCH_BACKGROUND.name,
    val createdAtMs: Long = System.currentTimeMillis()
)

/**
 * Deduplicated SHA-256 wallpaper & theme preset library.
 * Each image, GIF, or video is stored once at `files/wallpaper_library/<hash>.file` with a cached
 * JPEG thumbnail `<hash>.thumb.jpg`. Unused files are reclaimed via [collectGarbage].
 */
object ApexWallpaperLibrary {
    private const val MMKV_ID = "ApexWallpaperLibrary"
    private const val KEY_PRESETS_JSON = "presets_json"
    private const val THUMB_MAX = 480

    private val _presets = MutableStateFlow<List<ApexWallpaperPreset>>(emptyList())
    val presets: StateFlow<List<ApexWallpaperPreset>> = _presets.asStateFlow()

    @Volatile
    private var loaded = false

    val dir: File
        get() = File(PathManager.DIR_FILES_PRIVATE, "wallpaper_library")

    fun file(id: String): File = File(dir, "$id.file")

    fun thumb(id: String): File = File(dir, "$id.thumb.jpg")

    private fun mmkv(): MMKV = MMKV.mmkvWithID(MMKV_ID, MMKV.SINGLE_PROCESS_MODE)

    fun ensureLoaded() {
        if (loaded) return
        loaded = true
        val raw = runCatching { mmkv().decodeString(KEY_PRESETS_JSON) }.getOrNull()
        val parsed = raw?.let {
            runCatching { GLOBAL_JSON.decodeFromString<List<ApexWallpaperPreset>>(it) }.getOrNull()
        } ?: emptyList()
        _presets.value = parsed.filter { file(it.wallpaper.id).isFile }
    }

    /** Returns `false` for image, `true` for video, or `null` for unsupported files. */
    fun mediaKind(file: File): Boolean? = when {
        !file.isFile -> null
        file.isImageFile() -> false
        file.isVideoFile() -> true
        else -> null
    }

    /** Stores [source] in the content-addressed library and generates its thumbnail. */
    fun store(source: File): WallpaperRef? {
        val video = mediaKind(source) ?: return null
        dir.mkdirs()
        val id = sha256(source)
        val target = file(id)
        if (!target.isFile || target.length() != source.length()) {
            copyAtomically(source, target)
        }
        if (!thumb(id).isFile) {
            writeThumb(target, video, thumb(id))
        }
        return WallpaperRef(id = id, video = video)
    }

    /** Atomically restores [ref] into [target] (e.g., active launcher background). */
    fun restore(ref: WallpaperRef, target: File): Boolean {
        val source = file(ref.id)
        if (!source.isFile) return false
        copyAtomically(source, target)
        return true
    }

    /** Saves the current active launcher background & glass sliders as a reusable preset. */
    suspend fun saveCurrentAsPreset(
        activeBackgroundFile: File,
        label: String? = null
    ): ApexWallpaperPreset? = withContext(Dispatchers.IO) {
        ensureLoaded()
        val ref = store(activeBackgroundFile) ?: return@withContext null
        val existing = _presets.value
        val presetName = label?.takeIf { it.isNotBlank() } ?: "Preset #${existing.size + 1}"
        val preset = ApexWallpaperPreset(
            id = "${ref.id}_${System.currentTimeMillis()}",
            name = presetName,
            wallpaper = ref,
            opacityPercent = LauncherSettings.launcherBackgroundOpacity.getValue(),
            dimPercent = LauncherSettings.backgroundDim.getValue(),
            blurPercent = LauncherSettings.backgroundBlur.getValue(),
            accentMode = LauncherSettings.accentColorMode.getValue().name
        )
        val updated = listOf(preset) + existing.filterNot { it.wallpaper.id == ref.id }
        persistPresets(updated)
        preset
    }

    /** Removes [presetId] and garbage-collects any unreferenced wallpaper files. */
    suspend fun deletePreset(presetId: String) = withContext(Dispatchers.IO) {
        ensureLoaded()
        val updated = _presets.value.filterNot { it.id == presetId }
        persistPresets(updated)
        collectGarbage(updated.map { it.wallpaper.id }.toSet())
    }

    /** Deletes any cached wallpaper/thumbnail files whose hash is not in [keep]. */
    fun collectGarbage(keep: Set<String>) {
        dir.listFiles()?.forEach { f ->
            val id = f.name.substringBefore('.')
            if (id !in keep) FileUtils.deleteQuietly(f)
        }
    }

    private fun persistPresets(list: List<ApexWallpaperPreset>) {
        _presets.value = list
        runCatching {
            mmkv().encode(KEY_PRESETS_JSON, GLOBAL_JSON.encodeToString(list))
        }
    }

    private fun decodeThumb(file: File, video: Boolean, maxSide: Int = THUMB_MAX): Bitmap? = runCatching {
        if (video) videoFrame(file, maxSide) else decodeImage(file, maxSide)
    }.getOrNull()

    private fun writeThumb(file: File, video: Boolean, out: File) {
        val bmp = decodeThumb(file, video) ?: return
        runCatching {
            val tmp = File(out.parentFile, out.name + ".tmp")
            tmp.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 86, it) }
            if (!tmp.renameTo(out)) {
                FileUtils.copyFile(tmp, out)
                FileUtils.deleteQuietly(tmp)
            }
        }
        bmp.recycle()
    }

    private fun decodeImage(file: File, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val bmp = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null
        return scaleDown(bmp, maxSide)
    }

    private fun videoFrame(file: File, maxSide: Int): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val frame = if (Build.VERSION.SDK_INT >= 27) {
                retriever.getScaledFrameAtTime(
                    1_000_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    maxSide,
                    maxSide
                )
            } else {
                retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } ?: retriever.frameAtTime
            frame?.let { scaleDown(it, maxSide) }
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun scaleDown(bmp: Bitmap, maxSide: Int): Bitmap {
        val longest = max(bmp.width, bmp.height)
        if (longest <= maxSide) return bmp
        val scale = maxSide.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * scale).roundToInt().coerceAtLeast(1),
            (bmp.height * scale).roundToInt().coerceAtLeast(1),
            true
        )
        if (scaled != bmp) bmp.recycle()
        return scaled
    }

    private fun copyAtomically(source: File, target: File) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        FileUtils.deleteQuietly(tmp)
        FileUtils.copyFile(source, tmp)
        FileUtils.deleteQuietly(target)
        if (!tmp.renameTo(target)) {
            FileUtils.copyFile(tmp, target)
            FileUtils.deleteQuietly(tmp)
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered(1 shl 16).use { input ->
            val buffer = ByteArray(1 shl 16)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }.take(32)
    }
}
