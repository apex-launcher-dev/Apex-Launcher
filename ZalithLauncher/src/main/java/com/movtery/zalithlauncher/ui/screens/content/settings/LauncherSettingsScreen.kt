/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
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

package com.movtery.zalithlauncher.ui.screens.content.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import com.materialkolor.PaletteStyle
import com.movtery.colorpicker.ColorPickerController
import com.movtery.colorpicker.components.HueBarPicker
import com.movtery.colorpicker.rememberColorPickerController
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.launcher.profile.ApexProfileManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.enums.AppLanguage
import com.movtery.zalithlauncher.setting.enums.BackgroundBlur
import com.movtery.zalithlauncher.setting.enums.DarkMode
import com.movtery.zalithlauncher.setting.enums.HomeRightWidgetMode
import com.movtery.zalithlauncher.setting.enums.MirrorSourceType
import com.movtery.zalithlauncher.setting.enums.applyLanguage
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.AppDialog
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.RadioCard
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.liquidGlassContainerColor
import com.movtery.zalithlauncher.ui.components.rememberRecessedGlassBorder
import com.movtery.zalithlauncher.ui.theme.LiquidGlassTokens
import com.movtery.zalithlauncher.ui.theme.spacing
import kotlinx.coroutines.launch
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.components.toColorOrNull
import com.movtery.zalithlauncher.ui.components.toHex
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.DisabledAlpha
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.EnumSettingsCard
import com.movtery.zalithlauncher.ui.theme.AccentColorMode
import com.movtery.zalithlauncher.ui.theme.ApexWallpaperLibrary
import com.movtery.zalithlauncher.ui.theme.ApexWallpaperPreset
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.ui.systemLocaleStringResource
import com.movtery.zalithlauncher.ui.theme.ColorThemeType
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.file.zipDirectory
import com.movtery.zalithlauncher.utils.isChinaMainland
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.BackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "LauncherSettingsScreen"

private sealed interface CustomColorOperation {
    data object None : CustomColorOperation
    /** 展示自定义主题颜色 Dialog */
    data object Dialog: CustomColorOperation
}

@Composable
fun LauncherSettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
) {
    val context = LocalContext.current

    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Launcher, settingsScreenKey, false)
    ) { isVisible ->
        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) {
            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    var customColorOperation by remember { mutableStateOf<CustomColorOperation>(CustomColorOperation.None) }
                    CustomColorOperation(
                        customColorOperation = customColorOperation,
                        updateOperation = { customColorOperation = it }
                    )

                    EnumSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = LauncherSettings.accentColorMode,
                        title = stringResource(R.string.settings_launcher_accent_mode_title),
                        summary = stringResource(R.string.settings_launcher_accent_mode_summary),
                        entries = AccentColorMode.entries,
                        getRadioEnable = { enum ->
                            enum != AccentColorMode.SYSTEM || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        },
                        getRadioText = { enum ->
                            when (enum) {
                                AccentColorMode.MATCH_BACKGROUND -> stringResource(R.string.settings_launcher_accent_mode_match_background)
                                AccentColorMode.APEX_CRIMSON -> stringResource(R.string.settings_launcher_accent_mode_apex_crimson)
                                AccentColorMode.SYSTEM -> stringResource(R.string.settings_launcher_accent_mode_system)
                            }
                        }
                    )

                    EnumSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.launcherColorTheme,
                        title = stringResource(R.string.settings_launcher_color_theme_title),
                        summary = stringResource(R.string.settings_launcher_color_theme_summary),
                        entries = ColorThemeType.entries,
                        getRadioEnable = { enum ->
                            enum != ColorThemeType.DYNAMIC || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        },
                        getRadioText = { enum ->
                            when (enum) {
                                ColorThemeType.APEX_CRIMSON -> stringResource(R.string.theme_color_apex_crimson)
                                ColorThemeType.DYNAMIC -> stringResource(R.string.theme_color_dynamic)
                                ColorThemeType.EMBERMIRE -> stringResource(R.string.theme_color_embermire)
                                ColorThemeType.VELVET_ROSE -> stringResource(R.string.theme_color_velvet_rose)
                                ColorThemeType.MISTWAVE -> stringResource(R.string.theme_color_mistwave)
                                ColorThemeType.GLACIER -> stringResource(R.string.theme_color_glacier)
                                ColorThemeType.VERDANTFIELD -> stringResource(R.string.theme_color_verdant_field)
                                ColorThemeType.URBAN_ASH -> stringResource(R.string.theme_color_urban_ash)
                                ColorThemeType.VERDANT_DAWN -> stringResource(R.string.theme_color_verdant_dawn)
                                ColorThemeType.CUSTOM -> stringResource(R.string.generic_custom)
                            }
                        },
                        maxItemsInEachRow = 5,
                        onRadioClick = { enum ->
                            if (enum == ColorThemeType.CUSTOM) customColorOperation = CustomColorOperation.Dialog
                        }
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.launcherDarkMode,
                        items = DarkMode.entries,
                        title = stringResource(R.string.settings_launcher_dark_mode_title),
                        getItemText = { stringResource(it.textRes) }
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.launcherLanguage,
                        items = AppLanguage.entries,
                        title = systemLocaleStringResource(R.string.settings_launcher_language),
                        getItemText = {
                            if (it == AppLanguage.FOLLOW_SYSTEM) systemLocaleStringResource(it.textRes)
                            else stringResource(it.textRes)
                        },
                        onValueChange = {
                            applyLanguage(it)
                        }
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.launcherFestivalEffects,
                        title = stringResource(R.string.settings_launcher_festivals_effects_title),
                        summary = stringResource(R.string.settings_launcher_festivals_effects_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.launcherFullScreen,
                        title = stringResource(R.string.settings_launcher_full_screen_title),
                        summary = stringResource(R.string.settings_launcher_full_screen_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.showHomeSystemMonitor,
                        title = stringResource(R.string.settings_launcher_home_system_monitor_title),
                        summary = stringResource(R.string.settings_launcher_home_system_monitor_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.showHomeMediaPlayer,
                        title = stringResource(R.string.settings_launcher_home_media_player_title),
                        summary = stringResource(R.string.settings_launcher_home_media_player_summary)
                    )

                    EnumSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = LauncherSettings.homeRightWidgetMode,
                        title = stringResource(R.string.settings_launcher_home_right_widget_title),
                        summary = stringResource(R.string.settings_launcher_home_right_widget_summary),
                        entries = HomeRightWidgetMode.entries,
                        getRadioEnable = { true },
                        getRadioText = { enum ->
                            when (enum) {
                                HomeRightWidgetMode.CUSTOM_PHOTO -> stringResource(R.string.settings_launcher_home_right_widget_photo)
                                HomeRightWidgetMode.DISCORD_NEWS -> stringResource(R.string.settings_launcher_home_right_widget_news)
                                HomeRightWidgetMode.HIDDEN -> stringResource(R.string.settings_launcher_home_right_widget_hidden)
                            }
                        }
                    )

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle
                    ) {
                        HomeHeroBannerPhotoSetting(modifier = Modifier.fillMaxWidth())
                    }

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom
                    ) {
                        HomeShowcasePhotoSetting(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            //启动器背景设置板块
            LocalBackgroundViewModel.current?.let { backgroundViewModel ->
                AnimatedItem { ctx ->
                    SettingsCardColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animated(ctx)
                    ) {
                        SettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Top
                        ) {
                            CustomBackground(
                                modifier = Modifier.fillMaxWidth(),
                                backgroundViewModel = backgroundViewModel,
                                submitError = submitError
                            )
                        }

                        SettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle
                        ) {
                            WallpaperPresetsSetting(
                                modifier = Modifier.fillMaxWidth(),
                                backgroundViewModel = backgroundViewModel
                            )
                        }

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = LauncherSettings.launcherBackgroundOpacity,
                            title = stringResource(R.string.settings_launcher_background_opacity_title),
                            summary = stringResource(R.string.settings_launcher_background_opacity_summary),
                            valueRange = LauncherSettings.launcherBackgroundOpacity.floatRange,
                            suffix = "%",
                            enabled = backgroundViewModel.isValid,
                            fineTuningControl = true
                        )

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = LauncherSettings.backgroundDim,
                            title = stringResource(R.string.settings_launcher_background_dim_title),
                            summary = stringResource(R.string.settings_launcher_background_dim_summary),
                            valueRange = LauncherSettings.backgroundDim.floatRange,
                            suffix = "%",
                            enabled = backgroundViewModel.isValid,
                            fineTuningControl = true
                        )

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = LauncherSettings.videoBackgroundVolume,
                            title = stringResource(R.string.settings_launcher_background_video_volume_title),
                            summary = stringResource(R.string.settings_launcher_background_video_volume_summary),
                            valueRange = LauncherSettings.videoBackgroundVolume.floatRange,
                            suffix = "%",
                            enabled = backgroundViewModel.isValid && backgroundViewModel.isVideo,
                            fineTuningControl = true
                        )

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Bottom,
                            unit = LauncherSettings.backgroundBlur,
                            title = stringResource(R.string.settings_title_blur),
                            summary = stringResource(R.string.settings_launcher_background_blur_summary),
                            valueRange = LauncherSettings.backgroundBlur.floatRange,
                            suffix = "%",
                            enabled = backgroundViewModel.isValid,
                            fineTuningControl = true,
                            appendContent = {
                                val unit = LauncherSettings.backgroundBlurType
                                val state = unit.state
                                IconButton(
                                    modifier = Modifier
                                        .padding(start = 12.dp)
                                        .size(32.dp),
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = DisabledAlpha),
                                        disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = DisabledAlpha),
                                    ),
                                    onClick = {
                                        unit.save(state.switch())
                                    },
                                    enabled = backgroundViewModel.isValid,
                                ) {
                                    Crossfade(
                                        targetState = state
                                    ) { target ->
                                        val painter = when (target) {
                                            BackgroundBlur.Background -> painterResource(R.drawable.ic_blur_circular_outlined)
                                            BackgroundBlur.Foreground -> painterResource(R.drawable.ic_blur_circular_filled)
                                        }
                                        Icon(
                                            painter = painter,
                                            contentDescription = null
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            //动画设置板块
            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = LauncherSettings.launcherSwapAnimEnabled,
                        title = stringResource(R.string.settings_launcher_swap_anim_enabled_title),
                        summary = stringResource(R.string.settings_launcher_swap_anim_enabled_summary)
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = LauncherSettings.launcherAnimateSpeedLevel,
                        title = stringResource(R.string.settings_launcher_animate_speed_title),
                        summary = stringResource(R.string.settings_launcher_animate_speed_summary),
                        valueRange = LauncherSettings.launcherAnimateSpeedLevel.floatRange,
                        valueText = { value -> "×" + (value / 10f) },
                        enabled = LauncherSettings.launcherSwapAnimEnabled.state,
                    )
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    //这些镜像源都是为了改善中国大陆内陆的网络环境而存在的
                    //境外不需要这些镜像源，反而可能拖慢境外的下载速度
                    //所以不应该向中国境外开放这些选项
                    val isChinaMainland = remember { isChinaMainland() }
                    if (isChinaMainland) {
                        ListSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Top,
                            unit = LauncherSettings.gameDownloadSource,
                            items = MirrorSourceType.entries,
                            title = stringResource(R.string.settings_launcher_mirror_game_source_title),
                            getItemText = { stringResource(it.textRes) }
                        )

                        ListSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = LauncherSettings.addonPlatformSource,
                            items = MirrorSourceType.entries,
                            title = stringResource(R.string.settings_launcher_mirror_addon_platform_source_title),
                            getItemText = { stringResource(it.textRes) }
                        )
                    }

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = if (isChinaMainland) {
                            CardPosition.Middle
                        } else {
                            CardPosition.Top
                        },
                        unit = LauncherSettings.launcherLogRetentionDays,
                        title = stringResource(R.string.settings_launcher_log_retention_days_title),
                        summary = stringResource(R.string.settings_launcher_log_retention_days_summary),
                        valueRange = LauncherSettings.launcherLogRetentionDays.floatRange,
                        suffix = stringResource(R.string.unit_day)
                    )

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        title = stringResource(R.string.settings_launcher_log_share_title),
                        summary = stringResource(R.string.settings_launcher_log_share_summary),
                        onClick = {
                            TaskSystem.submitTask(
                                Task.runTask(
                                    id = "ZIP_LOGS",
                                    task = { task ->
                                        task.updateProgress(-1f)
                                        task.updateMessage(androidText(R.string.settings_launcher_log_share_packing))
                                        val logsFile = File(PathManager.DIR_CACHE, "logs.zip")
                                        withContext(Dispatchers.IO) {
                                            zipDirectory(
                                                sourceDir = PathManager.getLauncherLogsDir(context),
                                                outputZipFile = logsFile,
                                            )
                                        }
                                        task.updateProgress(1f)
                                        task.updateMessage(null)
                                        //分享压缩包
                                        shareFile(
                                            context = context,
                                            file = logsFile
                                        )
                                    },
                                    onError = { e ->
                                        Logger.error(TAG, "Failed to package log files.", e)
                                    }
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomColorOperation(
    customColorOperation: CustomColorOperation,
    updateOperation: (CustomColorOperation) -> Unit
) {
    when (customColorOperation) {
        is CustomColorOperation.None -> {}
        is CustomColorOperation.Dialog -> {
            var tempColor by remember {
                mutableStateOf(Color(LauncherSettings.launcherCustomColor.getValue()))
            }
            //配色主题临时状态
            val originalStyle = remember { LauncherSettings.launcherCustomPaletteStyle.getValue() }
            var paletteStyle by remember {
                mutableStateOf(originalStyle)
            }

            val colorController = rememberColorPickerController(initialColor = tempColor)
            val currentColor by remember(colorController) { colorController.color }

            CustomThemeDialog(
                colorController = colorController,
                paletteStyle = paletteStyle,
                onPaletteStyleChange = { style ->
                    paletteStyle = style
                    LauncherSettings.launcherCustomPaletteStyle.updateState(style)
                },
                onChangeFinished = {
                    LauncherSettings.launcherCustomColor.updateState(currentColor.toArgb())
                },
                onCancel = {
                    //还原颜色、配色主题
                    LauncherSettings.launcherCustomColor.updateState(colorController.getOriginalColor().toArgb())
                    LauncherSettings.launcherCustomPaletteStyle.updateState(originalStyle)
                    updateOperation(CustomColorOperation.None)
                },
                onConfirm = { selectedColor ->
                    LauncherSettings.launcherCustomColor.save(selectedColor.toArgb())
                    LauncherSettings.launcherCustomPaletteStyle.save(paletteStyle)
                    updateOperation(CustomColorOperation.None)
                },
            )
        }
    }
}

@Composable
private fun CustomThemeDialog(
    colorController: ColorPickerController,
    paletteStyle: PaletteStyle,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
    onChangeFinished: () -> Unit = {},
    onCancel: () -> Unit,
    onConfirm: (Color) -> Unit,
) {
    val selectedColor by colorController.color
    val selectedHex = remember(selectedColor) {
        selectedColor.toHex()
    }

    /**
     * 是否开启编辑Hex对话框
     */
    var editHex by remember {
        mutableStateOf(false)
    }

    AppDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .padding(all = 16.dp)
                    .heightIn(max = (maxHeight - 32.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight(),
                shadowElevation = 3.dp,
                color = cardColor(false),
                contentColor = onCardColor(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(all = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_launcher_color_theme_title),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .wrapContentHeight()
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val scrollState = rememberLazyListState()
                            //颜色风格
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fadeEdge(scrollState)
                                    .nonInteractiveScrollbar(
                                        state = scrollState.scrollIndicatorState!!,
                                        orientation = Orientation.Vertical,
                                    ),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                state = scrollState,
                            ) {
                                //标题
                                item {
                                    Text(
                                        text = stringResource(R.string.settings_launcher_color_theme_style),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                items(PaletteStyle.entries) { style ->
                                    RadioCard(
                                        selected = paletteStyle == style,
                                        text = style.name,
                                        onClick = {
                                            onPaletteStyleChange(style)
                                        }
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScrollWithBar(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HueBarPicker(
                                    modifier = Modifier
                                        .height(30.dp)
                                        .fillMaxWidth(),
                                    controller = colorController,
                                    onChangeFinished = onChangeFinished
                                )

                                //颜色预览
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    val originalColor = remember {
                                        colorController.getOriginalColor()
                                    }

                                    //初始颜色
                                    Text(
                                        text = originalColor.toHex(),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(30.dp)
                                            .background(color = originalColor)
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    //当前颜色
                                    Text(
                                        text = selectedHex,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(30.dp)
                                                .background(color = selectedColor)
                                        )
                                        //手动编辑Hex
                                        IconButton(
                                            modifier = Modifier.size(36.dp),
                                            onClick = { editHex = true }
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_edit_outlined),
                                                contentDescription = stringResource(R.string.theme_color_picker_edit_hex)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilledTonalButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onChangeFinished()
                                onCancel()
                            }
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onConfirm(selectedColor)
                            }
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_confirm))
                        }
                    }
                }
            }
        }
    }

    if (editHex) {
        var value by remember {
            mutableStateOf(selectedHex)
        }
        val newColor = remember(value) {
            //尝试转换为颜色对象
            value.toColorOrNull()
        }

        SimpleEditDialog(
            title = stringResource(R.string.theme_color_picker_edit_hex),
            value = value,
            onValueChange = { new ->
                value = new
            },
            isError = newColor == null,
            supportingText = {
                if (newColor == null) {
                    Text(text = stringResource(R.string.theme_color_picker_edit_hex_invalid))
                }
            },
            onDismissRequest = { editHex = false },
            onConfirm = {
                if (newColor != null) {
                    colorController.setColor(newColor.copy(alpha = 1f))
                    editHex = false
                }
            }
        )
    }
}

private sealed interface BackgroundOperation {
    data object None : BackgroundOperation
    data object PreReset : BackgroundOperation
    data object Reset : BackgroundOperation
}

@Composable
private fun CustomBackground(
    backgroundViewModel: BackgroundViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<BackgroundOperation>(BackgroundOperation.None) }

    BackgroundOperation(
        operation = operation,
        changeOperation = { operation = it },
        backgroundViewModel = backgroundViewModel
    )

    val importErrorText = stringResource(R.string.error_import_image)
    val filePicker = rememberLauncherForActivityResult(
        contract = MediaPickerContract(
            allowImages = true,
            allowVideos = true,
            allowMultiple = false
        )
    ) { result ->
        if (result != null) {
            TaskSystem.submitTask(
                Task.runTask(
                    dispatcher = Dispatchers.IO,
                    task = { task ->
                        task.updateMessage(androidText(R.string.settings_launcher_background_importing))
                        backgroundViewModel.import(context, result[0] /* 取决于上面的allowMultiple，此处一定会是单个元素的列表 */)
                    },
                    onError = { th ->
                        backgroundViewModel.delete()
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(importErrorText),
                                message = androidText(th.getMessageOrToString())
                            )
                        )
                    }
                )
            )
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { filePicker.launch(Unit) }
                .padding(all = 16.dp),
        ) {
            TitleAndSummary(
                title = stringResource(R.string.settings_launcher_background_title),
                summary = stringResource(R.string.settings_launcher_background_summary),
            )
        }

        AnimatedVisibility(
            modifier = Modifier.padding(horizontal = 16.dp),
            visible = backgroundViewModel.isValid
        ) {
            IconTextButton(
                painter = painterResource(R.drawable.ic_restart_alt),
                text = stringResource(R.string.generic_reset),
                onClick = {
                    if (operation == BackgroundOperation.None) {
                        operation = BackgroundOperation.PreReset
                    }
                }
            )
        }
    }
}

@Composable
private fun BackgroundOperation(
    operation: BackgroundOperation,
    changeOperation: (BackgroundOperation) -> Unit,
    backgroundViewModel: BackgroundViewModel
) {
    when (operation) {
        is BackgroundOperation.None -> {}
        is BackgroundOperation.PreReset -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_reset),
                text = stringResource(R.string.settings_launcher_background_reset_message),
                onConfirm = {
                    changeOperation(BackgroundOperation.Reset)
                },
                onDismiss = {
                    changeOperation(BackgroundOperation.None)
                }
            )
        }
        is BackgroundOperation.Reset -> {
            LaunchedEffect(Unit) {
                backgroundViewModel.delete()
                changeOperation(BackgroundOperation.None)
            }
        }
    }
}

@Composable
private fun WallpaperPresetsSetting(
    backgroundViewModel: BackgroundViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { ApexWallpaperLibrary.ensureLoaded() }
    val presets by ApexWallpaperLibrary.presets.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TitleAndSummary(
                    title = stringResource(R.string.settings_launcher_wallpaper_presets_title),
                    summary = stringResource(R.string.settings_launcher_wallpaper_presets_summary)
                )
            }
            AnimatedVisibility(visible = backgroundViewModel.isValid) {
                IconTextButton(
                    painter = painterResource(R.drawable.ic_add),
                    text = stringResource(R.string.settings_launcher_wallpaper_presets_save),
                    onClick = {
                        scope.launch {
                            ApexWallpaperLibrary.saveCurrentAsPreset(backgroundViewModel.backgroundFile)
                        }
                    }
                )
            }
        }

        if (presets.isEmpty()) {
            Text(
                text = stringResource(R.string.settings_launcher_wallpaper_presets_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(presets, key = { it.id }) { preset: ApexWallpaperPreset ->
                    val thumbFile = remember(preset.wallpaper.id) {
                        ApexWallpaperLibrary.thumb(preset.wallpaper.id)
                    }
                    val thumbPainter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(context)
                            .data(if (thumbFile.isFile) thumbFile else ApexWallpaperLibrary.file(preset.wallpaper.id))
                            .build()
                    )
                    Surface(
                        onClick = {
                            scope.launch {
                                if (backgroundViewModel.applyLibraryWallpaper(preset.wallpaper)) {
                                    LauncherSettings.launcherBackgroundOpacity.save(preset.opacityPercent)
                                    LauncherSettings.backgroundDim.save(preset.dimPercent)
                                    LauncherSettings.backgroundBlur.save(preset.blurPercent)
                                    runCatching { AccentColorMode.valueOf(preset.accentMode) }
                                        .getOrNull()
                                        ?.let { LauncherSettings.accentColorMode.save(it) }
                                }
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = rememberRecessedGlassBorder(),
                        modifier = Modifier
                            .width(124.dp)
                            .height(74.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = thumbPainter,
                                contentDescription = preset.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            IconButton(
                                onClick = {
                                    scope.launch { ApexWallpaperLibrary.deletePreset(preset.id) }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(26.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete_outlined),
                                    contentDescription = stringResource(R.string.generic_delete),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeroBannerPhotoSetting(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profileState by ApexProfileManager.state.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { ApexProfileManager.importCustomHero(context, uri) }
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .padding(all = 16.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.settings_launcher_home_hero_photo_title),
                summary = stringResource(R.string.settings_launcher_home_hero_photo_summary)
            )
        }
        AnimatedVisibility(
            modifier = Modifier.padding(horizontal = 16.dp),
            visible = profileState.customHeroPath != null
        ) {
            IconTextButton(
                painter = painterResource(R.drawable.ic_restart_alt),
                text = stringResource(R.string.generic_reset),
                onClick = { ApexProfileManager.clearCustomHero() }
            )
        }
    }
}

@Composable
private fun HomeShowcasePhotoSetting(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profileState by ApexProfileManager.state.collectAsStateWithLifecycle()
    var showCropEditor by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = ApexProfileManager.importCustomShowcase(context, uri)
                if (res.isSuccess) {
                    showCropEditor = true
                }
            }
        }
    }

    val showcaseFile = remember(profileState.customShowcasePath) {
        profileState.customShowcasePath?.takeIf { it.isNotBlank() }?.let(::File)
    }
    val showcaseRequest = remember(context, showcaseFile, profileState.customShowcaseVersion) {
        showcaseFile?.let { file ->
            ImageRequest.Builder(context)
                .data(file)
                .memoryCacheKey("apex_showcase_${profileState.customShowcaseVersion}_$file")
                .build()
        }
    }
    val showcasePainter = showcaseRequest?.let { rememberAsyncImagePainter(model = it) }

    if (showCropEditor && showcasePainter != null && profileState.customShowcasePath != null) {
        SettingsShowcaseCropEditorDialog(
            painter = showcasePainter,
            initialScale = profileState.customShowcaseScale,
            initialOffsetX = profileState.customShowcaseOffsetX,
            initialOffsetY = profileState.customShowcaseOffsetY,
            initialFitMode = profileState.customShowcaseFitMode,
            onDismiss = { showCropEditor = false },
            onSave = { scale, offsetX, offsetY, fitMode ->
                ApexProfileManager.saveShowcaseTransform(scale, offsetX, offsetY, fitMode)
                showCropEditor = false
            }
        )
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .padding(all = 16.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.settings_launcher_home_showcase_photo_title),
                summary = stringResource(R.string.settings_launcher_home_showcase_photo_summary)
            )
        }
        AnimatedVisibility(
            modifier = Modifier.padding(end = 16.dp),
            visible = profileState.customShowcasePath != null
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconTextButton(
                    painter = painterResource(R.drawable.ic_image_outlined),
                    text = stringResource(R.string.apex_showcase_adjust_button),
                    onClick = { showCropEditor = true }
                )
                IconTextButton(
                    painter = painterResource(R.drawable.ic_restart_alt),
                    text = stringResource(R.string.generic_reset),
                    onClick = { ApexProfileManager.clearCustomShowcase() }
                )
            }
        }
    }
}

@Composable
private fun SettingsShowcaseCropEditorDialog(
    painter: AsyncImagePainter,
    initialScale: Float,
    initialOffsetX: Float,
    initialOffsetY: Float,
    initialFitMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (scale: Float, offsetX: Float, offsetY: Float, fitMode: Boolean) -> Unit,
) {
    var scale by remember {
        mutableFloatStateOf(initialScale.coerceIn(SHOWCASE_MIN_SCALE, SHOWCASE_MAX_SCALE))
    }
    var offsetX by remember { mutableFloatStateOf(initialOffsetX) }
    var offsetY by remember { mutableFloatStateOf(initialOffsetY) }
    var fitMode by remember { mutableStateOf(initialFitMode) }
    var frameSize by remember { mutableStateOf(IntSize.Zero) }
    val subSurfaceColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        isSubSurface = true
    )
    val recessedBorder = rememberRecessedGlassBorder()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.apex_showcase_editor_title),
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)
            ) {
                Text(
                    text = stringResource(R.string.apex_showcase_editor_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = subSurfaceColor,
                    border = recessedBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(SHOWCASE_CARD_ASPECT_RATIO)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.large)
                            .onSizeChanged { frameSize = it }
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextScale = (scale * zoom).coerceIn(SHOWCASE_MIN_SCALE, SHOWCASE_MAX_SCALE)
                                    val maxNorm = SHOWCASE_BASE_PAN_LIMIT + (nextScale - 1f).coerceAtLeast(0f) / 2f
                                    val w = frameSize.width.coerceAtLeast(1).toFloat()
                                    val h = frameSize.height.coerceAtLeast(1).toFloat()
                                    scale = nextScale
                                    offsetX = (offsetX + pan.x / w).coerceIn(-maxNorm, maxNorm)
                                    offsetY = (offsetY + pan.y / h).coerceIn(-maxNorm, maxNorm)
                                }
                            }
                    ) {
                        val tx = offsetX * frameSize.width
                        val ty = offsetY * frameSize.height
                        Image(
                            painter = painter,
                            contentDescription = null,
                            contentScale = if (fitMode) ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = tx
                                    translationY = ty
                                }
                        )
                        val gridColor = Color.White.copy(alpha = LiquidGlassTokens.CROP_GRID_ALPHA)
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val thirdW = size.width / SHOWCASE_GRID_DIVISIONS
                            val thirdH = size.height / SHOWCASE_GRID_DIVISIONS
                            drawLine(gridColor, Offset(thirdW, 0f), Offset(thirdW, size.height))
                            drawLine(gridColor, Offset(thirdW * 2f, 0f), Offset(thirdW * 2f, size.height))
                            drawLine(gridColor, Offset(0f, thirdH), Offset(size.width, thirdH))
                            drawLine(gridColor, Offset(0f, thirdH * 2f), Offset(size.width, thirdH * 2f))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                ) {
                    Surface(
                        onClick = {
                            fitMode = false
                            if (scale < 1f) scale = 1f
                        },
                        shape = MaterialTheme.shapes.small,
                        color = if (!fitMode) MaterialTheme.colorScheme.primary.copy(
                            alpha = LiquidGlassTokens.SELECTED_PILL_ALPHA_DARK
                        ) else subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier
                            .weight(1f)
                            .height(MaterialTheme.spacing.headerChipHeight)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.apex_showcase_mode_crop),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!fitMode) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            fitMode = true
                            offsetX = 0f
                            offsetY = 0f
                        },
                        shape = MaterialTheme.shapes.small,
                        color = if (fitMode) MaterialTheme.colorScheme.primary.copy(
                            alpha = LiquidGlassTokens.SELECTED_PILL_ALPHA_DARK
                        ) else subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier
                            .weight(1f)
                            .height(MaterialTheme.spacing.headerChipHeight)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.apex_showcase_mode_fit),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (fitMode) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                ) {
                    Text(
                        text = "${stringResource(R.string.apex_showcase_zoom_label)} ${(scale * SHOWCASE_PERCENT_FACTOR).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = scale,
                        onValueChange = { next ->
                            scale = next
                            val maxNorm = SHOWCASE_BASE_PAN_LIMIT + (next - 1f).coerceAtLeast(0f) / 2f
                            offsetX = offsetX.coerceIn(-maxNorm, maxNorm)
                            offsetY = offsetY.coerceIn(-maxNorm, maxNorm)
                        },
                        valueRange = SHOWCASE_MIN_SCALE..SHOWCASE_MAX_SCALE,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(scale, offsetX, offsetY, fitMode) }) {
                Text(text = stringResource(R.string.generic_confirm))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
                TextButton(
                    onClick = {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                        fitMode = false
                    }
                ) {
                    Text(text = stringResource(R.string.generic_reset))
                }
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.generic_cancel))
                }
            }
        }
    )
}

private const val SHOWCASE_MIN_SCALE = 0.4f
private const val SHOWCASE_MAX_SCALE = 4f
private const val SHOWCASE_BASE_PAN_LIMIT = 0.75f
private const val SHOWCASE_GRID_DIVISIONS = 3f
private const val SHOWCASE_CARD_ASPECT_RATIO = 1.45f
private const val SHOWCASE_PERCENT_FACTOR = 100f