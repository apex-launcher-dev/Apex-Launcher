/*
 * Apex Launcher (derivative of Zalith Launcher 2)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 * Additional Terms: see APEX_LICENSE.md (GPL-3.0 Section 7).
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

package com.movtery.zalithlauncher.launcher.media

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private const val MAX_ARTWORK_DIM_PX = 128

private val KNOWN_MEDIA_APPS: Map<String, String> = mapOf(
    "com.google.android.apps.youtube.music" to "YouTube Music",
    "com.spotify.music" to "Spotify",
    "com.spotify.lite" to "Spotify Lite",
    "com.google.android.youtube" to "YouTube",
    "com.apple.android.music" to "Apple Music",
    "com.soundcloud.android" to "SoundCloud",
    "com.aspiro.tidal" to "TIDAL",
    "com.maxmpz.audioplayer" to "Poweramp",
    "com.aimp.player" to "AIMP",
    "com.amazon.mp3" to "Amazon Music",
    "com.zhiliaoapp.musically" to "TikTok",
    "com.ss.android.ugc.trill" to "TikTok",
    "com.android.chrome" to "Chrome"
)

private val PLAYER_PRIORITY: List<String> = listOf(
    "com.google.android.apps.youtube.music",
    "com.spotify.music",
    "com.spotify.lite",
    "com.apple.android.music",
    "com.soundcloud.android",
    "com.maxmpz.audioplayer",
    "com.aimp.player",
    "com.google.android.youtube"
)

data class MediaSessionSummary(
    val packageName: String,
    val playerDisplayName: String,
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val isBuffering: Boolean
)

data class ActiveMediaState(
    val hasListenerPermission: Boolean = false,
    val isAudioActive: Boolean = false,
    val isPlaying: Boolean = false,
    val packageName: String? = null,
    val playerDisplayName: String? = null,
    val title: String? = null,
    val artist: String? = null,
    val albumArt: Bitmap? = null
) {
    val hasTrackMetadata: Boolean
        get() = !title.isNullOrBlank()
}

/**
 * Resolves a friendly media player label for common Android music packages or via PackageManager.
 */
fun resolveMediaAppLabel(
    packageName: String?,
    pmLabelResolver: ((String) -> String?)? = null
): String? {
    val pkg = packageName?.takeIf { it.isNotBlank() } ?: return null
    KNOWN_MEDIA_APPS[pkg]?.let { return it }
    pmLabelResolver?.invoke(pkg)?.takeIf { it.isNotBlank() }?.let { return it }
    return pkg.substringAfterLast('.').replaceFirstChar { ch -> ch.uppercase() }
}

/**
 * Picks the best active media controller candidate, preferring playing streams and recognized
 * music apps over idle background tabs.
 */
fun selectPrimaryMediaSession(sessions: List<MediaSessionSummary>): MediaSessionSummary? {
    if (sessions.isEmpty()) return null
    return sessions.maxWithOrNull(
        compareBy<MediaSessionSummary> { it.isPlaying }
            .thenBy { it.isBuffering }
            .thenBy { it.title.isNotBlank() }
            .thenBy {
                val idx = PLAYER_PRIORITY.indexOf(it.packageName)
                if (idx >= 0) PLAYER_PRIORITY.size - idx else -1
            }
    )
}

/**
 * Observes permissionless audio playback state via [AudioManager] and dispatches media key events.
 */
class MediaPlaybackMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    fun buildOpenPlayerIntent(packageName: String?): Intent? {
        val pkg = packageName?.takeIf { it.isNotBlank() } ?: return null
        return appContext.packageManager.getLaunchIntentForPackage(pkg)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun togglePlayPause() {
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    }

    fun skipNext() {
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun skipPrevious() {
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    fun observe(): Flow<ActiveMediaState> = callbackFlow {
        fun emitSnapshot() {
            val audioPlaying = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)
            trySend(
                ActiveMediaState(
                    hasListenerPermission = false,
                    isAudioActive = audioPlaying,
                    isPlaying = audioPlaying
                )
            )
        }

        val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
            override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
                emitSnapshot()
            }
        }

        runCatching {
            audioManager?.registerAudioPlaybackCallback(playbackCallback, mainHandler)
        }

        emitSnapshot()

        awaitClose {
            runCatching { audioManager?.unregisterAudioPlaybackCallback(playbackCallback) }
        }
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        runCatching {
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }
}
