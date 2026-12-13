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

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.movtery.guide.GuideSide
import com.movtery.guide.guideNode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.enums.HomeRightWidgetMode
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.launcher.media.ActiveMediaState
import com.movtery.zalithlauncher.launcher.media.MediaPlaybackMonitor
import com.movtery.zalithlauncher.launcher.news.NewsItem
import com.movtery.zalithlauncher.launcher.news.NewsUiState
import com.movtery.zalithlauncher.launcher.profile.ApexProfileManager
import com.movtery.zalithlauncher.launcher.profile.ApexProfileState
import com.movtery.zalithlauncher.ui.components.ApexProfileAvatar
import com.movtery.zalithlauncher.ui.components.liquidGlassContainerColor
import com.movtery.zalithlauncher.ui.components.liquidGlassGlossyButtonOverlay
import com.movtery.zalithlauncher.ui.components.liquidGlassSurface
import com.movtery.zalithlauncher.ui.components.rememberRecessedGlassBorder
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.LiquidGlassTokens
import com.movtery.zalithlauncher.ui.theme.spacing
import com.movtery.zalithlauncher.utils.device.CpuTelemetrySource
import com.movtery.zalithlauncher.utils.device.GpuDetector
import com.movtery.zalithlauncher.utils.device.GpuInfo
import com.movtery.zalithlauncher.utils.device.SystemTelemetryReader
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.utils.string.maskEmailAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Material You Expressive home dashboard with Liquid Glass cards, active player launch controls,
 * Discord announcements, live system RAM/CPU telemetry, and active media playback detection.
 */
@Composable
fun ApexHomeOverview(
    account: Account?,
    profileState: ApexProfileState,
    version: Version?,
    isRefreshingVersion: Boolean,
    newsState: NewsUiState,
    onLaunchGame: (Version?) -> Unit,
    onSelectVersionClick: () -> Unit,
    onVersionSettingsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onGpuSettingsClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onRefreshNews: () -> Unit,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gpuInfo by produceState<GpuInfo?>(initialValue = GpuDetector.peekCached()) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                GpuDetector.detectGpu()
            }
        }
    }

    var selectedNewsItem by remember { mutableStateOf<NewsItem?>(null) }
    val rightWidgetMode = LauncherSettings.homeRightWidgetMode.state

    if (rightWidgetMode == HomeRightWidgetMode.DISCORD_NEWS) {
        DiscordNewsDetailSheet(
            item = selectedNewsItem,
            onDismiss = { selectedNewsItem = null },
            onOpenLink = onOpenLink
        )
    }

    val configuration = LocalConfiguration.current
    val isWide = Dp(configuration.screenWidthDp.toFloat()) >= MaterialTheme.spacing.compactBreakpoint
    val isCompactHeight = Dp(configuration.screenHeightDp.toFloat()) < MaterialTheme.spacing.compactHeightBreakpoint
    val outerPadding = if (isCompactHeight) MaterialTheme.spacing.md else MaterialTheme.spacing.lg
    val sectionGap = if (isCompactHeight) MaterialTheme.spacing.md else MaterialTheme.spacing.lg
    val showTelemetry = LauncherSettings.showHomeSystemMonitor.state
    val showMedia = LauncherSettings.showHomeMediaPlayer.state

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(outerPadding)
    ) {
        if (isWide) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(sectionGap)
            ) {
                // Top Row: 60/40 asymmetrical bento (Hero Welcome Banner + Play/Launch Card)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(sectionGap),
                    verticalAlignment = Alignment.Top
                ) {
                    HeroBannerCard(
                        account = account,
                        profileState = profileState,
                        version = version,
                        gpuInfo = gpuInfo,
                        compactMode = isCompactHeight,
                        onSelectVersionClick = onSelectVersionClick,
                        onGpuSettingsClick = onGpuSettingsClick,
                        modifier = Modifier
                            .weight(LiquidGlassTokens.BENTO_HERO_WEIGHT)
                            .fillMaxHeight()
                    )

                    PlayVersionCard(
                        version = version,
                        isRefreshingVersion = isRefreshingVersion,
                        compactMode = isCompactHeight,
                        onLaunchGame = onLaunchGame,
                        onSelectVersionClick = onSelectVersionClick,
                        onVersionSettingsClick = onVersionSettingsClick,
                        onDownloadClick = onDownloadClick,
                        modifier = Modifier
                            .weight(LiquidGlassTokens.BENTO_SIDE_WEIGHT)
                            .fillMaxHeight()
                    )
                }

                // Bottom Row: 3-column fluid bento (System Monitor + Account + Pure Photo Card)
                val bottomMinHeight = if (isCompactHeight) {
                    MaterialTheme.spacing.bentoBottomCompactHeight
                } else {
                    MaterialTheme.spacing.bentoBottomMinHeight
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .heightIn(min = bottomMinHeight),
                    horizontalArrangement = Arrangement.spacedBy(sectionGap),
                    verticalAlignment = Alignment.Top
                ) {
                    if (showTelemetry) {
                        SystemTelemetryCard(
                            compactMode = isCompactHeight,
                            modifier = Modifier
                                .weight(LiquidGlassTokens.BENTO_TELEMETRY_WEIGHT)
                                .fillMaxHeight()
                        )
                    }

                    AccountProfileCard(
                        account = account,
                        profileState = profileState,
                        compactMode = isCompactHeight,
                        onAccountClick = onAccountClick,
                        modifier = Modifier
                            .weight(LiquidGlassTokens.BENTO_SIDE_WEIGHT)
                            .fillMaxHeight()
                    )

                    when (rightWidgetMode) {
                        HomeRightWidgetMode.CUSTOM_PHOTO -> {
                            CustomShowcaseCard(
                                profileState = profileState,
                                compactMode = isCompactHeight,
                                onHideWidget = {
                                    LauncherSettings.homeRightWidgetMode.save(HomeRightWidgetMode.HIDDEN)
                                },
                                modifier = Modifier
                                    .weight(LiquidGlassTokens.BENTO_SIDE_WEIGHT)
                                    .fillMaxHeight()
                            )
                        }
                        HomeRightWidgetMode.DISCORD_NEWS -> {
                            DiscordNewsCard(
                                uiState = newsState,
                                onRefresh = onRefreshNews,
                                onSelectItem = { selectedNewsItem = it },
                                onOpenLink = onOpenLink,
                                compactMode = isCompactHeight,
                                modifier = Modifier
                                    .weight(LiquidGlassTokens.BENTO_SIDE_WEIGHT)
                                    .fillMaxHeight()
                            )
                        }
                        HomeRightWidgetMode.HIDDEN -> {
                            Spacer(modifier = Modifier.weight(LiquidGlassTokens.BENTO_SIDE_WEIGHT))
                        }
                    }
                }

                if (showMedia) {
                    NowPlayingMediaCard(
                        compactMode = isCompactHeight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(sectionGap)
            ) {
                HeroBannerCard(
                    account = account,
                    profileState = profileState,
                    version = version,
                    gpuInfo = gpuInfo,
                    compactMode = isCompactHeight,
                    onSelectVersionClick = onSelectVersionClick,
                    onGpuSettingsClick = onGpuSettingsClick
                )
                PlayVersionCard(
                    version = version,
                    isRefreshingVersion = isRefreshingVersion,
                    compactMode = isCompactHeight,
                    onLaunchGame = onLaunchGame,
                    onSelectVersionClick = onSelectVersionClick,
                    onVersionSettingsClick = onVersionSettingsClick,
                    onDownloadClick = onDownloadClick
                )
                AccountProfileCard(
                    account = account,
                    profileState = profileState,
                    compactMode = isCompactHeight,
                    onAccountClick = onAccountClick
                )
                when (rightWidgetMode) {
                    HomeRightWidgetMode.CUSTOM_PHOTO -> {
                        CustomShowcaseCard(
                            profileState = profileState,
                            compactMode = isCompactHeight,
                            onHideWidget = {
                                LauncherSettings.homeRightWidgetMode.save(HomeRightWidgetMode.HIDDEN)
                            }
                        )
                    }
                    HomeRightWidgetMode.DISCORD_NEWS -> {
                        DiscordNewsCard(
                            uiState = newsState,
                            onRefresh = onRefreshNews,
                            onSelectItem = { selectedNewsItem = it },
                            onOpenLink = onOpenLink,
                            compactMode = isCompactHeight
                        )
                    }
                    HomeRightWidgetMode.HIDDEN -> Unit
                }
                if (showTelemetry) {
                    SystemTelemetryCard(compactMode = isCompactHeight)
                }
                if (showMedia) {
                    NowPlayingMediaCard(compactMode = isCompactHeight)
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    account: Account?,
    profileState: ApexProfileState,
    version: Version?,
    gpuInfo: GpuInfo?,
    compactMode: Boolean,
    onSelectVersionClick: () -> Unit,
    onGpuSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val heroPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                ApexProfileManager.importCustomHero(context, uri)
            }
        }
    }

    val cardContainerColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    val subSurfaceColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        isSubSurface = true
    )
    val recessedBorder = rememberRecessedGlassBorder()
    val heroFile = remember(profileState.customHeroPath) {
        profileState.customHeroPath?.takeIf { it.isNotBlank() }?.let(::File)
    }
    val heroPainter = if (heroFile != null) {
        val request = remember(context, heroFile, profileState.customHeroVersion) {
            ImageRequest.Builder(context)
                .data(heroFile)
                .memoryCacheKey("apex_hero_${profileState.customHeroVersion}_$heroFile")
                .crossfade(true)
                .build()
        }
        rememberAsyncImagePainter(model = request)
    } else {
        null
    }
    val heroPainterState = heroPainter?.state?.collectAsStateWithLifecycle()?.value
    val hasHeroPhoto = heroPainter != null && heroPainterState is AsyncImagePainter.State.Success
    val contentSpacing = if (compactMode) MaterialTheme.spacing.sm else MaterialTheme.spacing.md

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = cardContainerColor,
                accentGlowColor = MaterialTheme.colorScheme.primary.copy(
                    alpha = LiquidGlassTokens.MEDIA_TINT_ALPHA
                )
            ),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (heroPainter != null) {
                Image(
                    painter = heroPainter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                if (hasHeroPhoto) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        LiquidGlassTokens.NeutralGlassDark.copy(
                                            alpha = LiquidGlassTokens.HERO_LEFT_SCRIM_START_ALPHA
                                        ),
                                        LiquidGlassTokens.NeutralGlassDark.copy(
                                            alpha = LiquidGlassTokens.HERO_LEFT_SCRIM_MID_ALPHA
                                        ),
                                        LiquidGlassTokens.NeutralGlassDark.copy(
                                            alpha = LiquidGlassTokens.HERO_LEFT_SCRIM_END_ALPHA
                                        )
                                    )
                                )
                            )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (compactMode) MaterialTheme.spacing.md else MaterialTheme.spacing.lg),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                ) {
                    Text(
                        text = stringResource(R.string.apex_home_welcome_back),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(
                            alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                        ),
                        maxLines = 1
                    )
                    val headline = account?.username
                        ?: profileState.googleProfile?.displayName
                        ?: "Apex Launcher"
                    Text(
                        text = headline,
                        style = if (compactMode) {
                            MaterialTheme.typography.headlineSmall
                        } else {
                            MaterialTheme.typography.headlineMedium
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.padding(top = MaterialTheme.spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (version != null && version.isValid()) {
                            Surface(
                                shape = CircleShape,
                                color = subSurfaceColor,
                                border = recessedBorder,
                                onClick = onSelectVersionClick
                            ) {
                                Text(
                                    text = version.getVersionName(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(
                                        horizontal = MaterialTheme.spacing.md,
                                        vertical = MaterialTheme.spacing.xs
                                    )
                                )
                            }
                        }
                        gpuInfo?.let { gpu ->
                            val badgeLabel = if (gpu.isMali) {
                                gpu.rendererRaw.ifBlank { gpu.maliArchitecture.displayName }
                            } else {
                                gpu.vendor.displayName
                            }
                            Surface(
                                shape = CircleShape,
                                color = subSurfaceColor,
                                border = recessedBorder,
                                onClick = onGpuSettingsClick
                            ) {
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(
                                        horizontal = MaterialTheme.spacing.md,
                                        vertical = MaterialTheme.spacing.xs
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(contentSpacing))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                ) {
                    val gpuActionLabel = if (gpuInfo?.isMali == true) {
                        stringResource(R.string.apex_home_chip_mali_tuning)
                    } else {
                        stringResource(R.string.settings_tab_renderer)
                    }
                    Surface(
                        onClick = onGpuSettingsClick,
                        shape = CircleShape,
                        color = subSurfaceColor,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = recessedBorder,
                        modifier = Modifier
                            .height(MaterialTheme.spacing.floatingIconSize)
                            .guideNode(
                                key = GuideKeys.Main.Step.CardTip,
                                holeShape = CircleShape,
                                preferSide = GuideSide.Above
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_video_settings),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(MaterialTheme.spacing.iconSm)
                            )
                            Text(
                                text = gpuActionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier.size(MaterialTheme.spacing.floatingIconSize),
                        onClick = {
                            heroPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_image_outlined),
                                contentDescription = stringResource(R.string.apex_home_hero_pick_photo_cd),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(MaterialTheme.spacing.iconSm)
                            )
                        }
                    }

                    if (profileState.customHeroPath != null) {
                        Surface(
                            shape = CircleShape,
                            color = subSurfaceColor,
                            border = recessedBorder,
                            modifier = Modifier.size(MaterialTheme.spacing.floatingIconSize),
                            onClick = { ApexProfileManager.clearCustomHero() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete_outlined),
                                    contentDescription = stringResource(R.string.apex_home_hero_clear_photo_cd),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(MaterialTheme.spacing.iconSm)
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
private fun PlayVersionCard(
    version: Version?,
    isRefreshingVersion: Boolean,
    compactMode: Boolean,
    onLaunchGame: (Version?) -> Unit,
    onSelectVersionClick: () -> Unit,
    onVersionSettingsClick: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardContainerColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    val subSurfaceColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        isSubSurface = true
    )
    val recessedBorder = rememberRecessedGlassBorder()
    val ctaHeight = if (compactMode) {
        MaterialTheme.spacing.hero
    } else {
        MaterialTheme.spacing.actionHeight
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = cardContainerColor,
                accentGlowColor = MaterialTheme.colorScheme.primary.copy(
                    alpha = LiquidGlassTokens.MEDIA_TINT_ALPHA
                )
            ),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compactMode) MaterialTheme.spacing.md else MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_dashboard_outlined),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(MaterialTheme.spacing.iconSm)
                    )
                    Text(
                        text = stringResource(R.string.apex_home_version_card_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(
                            alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                        ),
                        maxLines = 1
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = subSurfaceColor,
                    border = recessedBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isRefreshingVersion) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MaterialTheme.spacing.md)
                        )
                    } else if (version != null && version.isValid()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onSelectVersionClick)
                                .padding(if (compactMode) MaterialTheme.spacing.sm else MaterialTheme.spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                        ) {
                            VersionIconImage(
                                modifier = Modifier.size(MaterialTheme.spacing.hero),
                                version = version
                            )
                            Column(modifier = Modifier.weight(HALF_ROW_WEIGHT)) {
                                Text(
                                    text = version.getVersionName(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = version.getVersionSummary(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                        alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onSelectVersionClick)
                                .padding(MaterialTheme.spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(HALF_ROW_WEIGHT)) {
                                Text(
                                    text = stringResource(R.string.apex_home_no_version_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.apex_home_no_version_summary),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_download_2_filled),
                                contentDescription = stringResource(R.string.generic_download),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (version != null && version.isValid()) {
                            onLaunchGame(version)
                        } else {
                            onDownloadClick()
                        }
                    },
                    modifier = Modifier
                        .weight(HALF_ROW_WEIGHT)
                        .heightIn(min = ctaHeight)
                        .clip(CircleShape)
                        .liquidGlassGlossyButtonOverlay(CircleShape)
                        .guideNode(
                            key = GuideKeys.Main.Step.VersionList,
                            holeShape = CircleShape,
                            preferSide = GuideSide.Above
                        ),
                    shape = CircleShape,
                    colors = run {
                        val primaryBase = MaterialTheme.colorScheme.primary
                        val ctaContent = if (primaryBase.luminance() > LiquidGlassTokens.CTA_LUMINANCE_THRESHOLD) {
                            MaterialTheme.colorScheme.scrim
                        } else {
                            Color.White
                        }
                        ButtonDefaults.buttonColors(
                            containerColor = primaryBase.copy(alpha = LiquidGlassTokens.CTA_GLASS_ALPHA),
                            contentColor = ctaContent
                        )
                    }
                ) {
                    Icon(
                        painter = painterResource(
                            if (version != null && version.isValid()) {
                                R.drawable.ic_play_arrow_filled
                            } else {
                                R.drawable.ic_download_2_filled
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(MaterialTheme.spacing.iconLg)
                    )
                    Text(
                        text = if (version != null && version.isValid()) {
                            stringResource(R.string.main_launch_game)
                        } else {
                            stringResource(R.string.apex_home_install_minecraft)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.padding(start = MaterialTheme.spacing.sm)
                    )
                }

                if (version != null && version.isValid()) {
                    Surface(
                        onClick = onVersionSettingsClick,
                        shape = CircleShape,
                        color = subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier.size(ctaHeight)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_settings_filled),
                                contentDescription = stringResource(R.string.versions_manage_settings),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(MaterialTheme.spacing.iconMd)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountProfileCard(
    account: Account?,
    profileState: ApexProfileState,
    compactMode: Boolean,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardContainerColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    val subSurfaceColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        isSubSurface = true
    )
    val recessedBorder = rememberRecessedGlassBorder()
    var revealEmail by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = cardContainerColor,
                accentGlowColor = MaterialTheme.colorScheme.primary.copy(
                    alpha = LiquidGlassTokens.MEDIA_TINT_ALPHA
                )
            )
            .guideNode(
                key = GuideKeys.Main.Step.Account,
                holeShape = MaterialTheme.shapes.extraLarge,
                preferSide = GuideSide.Below
            ),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onAccountClick)
                .padding(if (compactMode) MaterialTheme.spacing.md else MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(MaterialTheme.spacing.iconSm)
                    )
                    Text(
                        text = stringResource(R.string.apex_home_account_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                }

                Surface(
                    onClick = onAccountClick,
                    shape = CircleShape,
                    color = subSurfaceColor,
                    border = recessedBorder
                ) {
                    Text(
                        text = stringResource(R.string.apex_home_chip_accounts),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        modifier = Modifier.padding(
                            horizontal = MaterialTheme.spacing.md,
                            vertical = MaterialTheme.spacing.xs
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)
            ) {
                ApexProfileAvatar(
                    profileState = profileState,
                    account = account,
                    avatarSize = MaterialTheme.spacing.avatarLg
                )
                Column(
                    modifier = Modifier.weight(HALF_ROW_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs)
                ) {
                    val primaryName = account?.username
                        ?: profileState.googleProfile?.displayName
                        ?: stringResource(R.string.apex_profile_not_logged)
                    Text(
                        text = primaryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val googleEmail = profileState.googleProfile?.email
                    if (googleEmail != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                        ) {
                            Text(
                                text = if (revealEmail) googleEmail else maskEmailAddress(googleEmail),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(HALF_ROW_WEIGHT, fill = false)
                            )
                            Icon(
                                painter = painterResource(
                                    if (revealEmail) R.drawable.ic_visibility_off_outlined
                                    else R.drawable.ic_visibility_outlined
                                ),
                                contentDescription = stringResource(R.string.apex_home_toggle_email_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(MaterialTheme.spacing.iconSm)
                                    .clickable { revealEmail = !revealEmail }
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.apex_home_tap_manage_account),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Half-width bottom-left Liquid Glass telemetry card displaying available RAM and CPU load.
 * State observation is scoped strictly inside this composable so periodic ticks never recompose siblings.
 */
@Composable
private fun SystemTelemetryCard(
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reader = remember(context) { SystemTelemetryReader(context) }
    val telemetryFlow = remember(reader) { reader.observe() }
    val telemetry by telemetryFlow.collectAsStateWithLifecycle(initialValue = null)

    val cardContainerColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    val subSurfaceColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        isSubSurface = true
    )
    val recessedBorder = rememberRecessedGlassBorder()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = cardContainerColor,
                accentGlowColor = MaterialTheme.colorScheme.primary.copy(
                    alpha = LiquidGlassTokens.MEDIA_TINT_ALPHA
                )
            ),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compactMode) MaterialTheme.spacing.md else MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_info_outlined),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(MaterialTheme.spacing.iconMd)
                    )
                    Text(
                        text = stringResource(R.string.apex_telemetry_title),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                telemetry?.let { snap ->
                    val sourceLabel = when (snap.cpuSource) {
                        CpuTelemetrySource.PROC_STAT -> stringResource(R.string.apex_telemetry_cpu_source_proc)
                        CpuTelemetrySource.CPU_FREQUENCY -> stringResource(R.string.apex_telemetry_cpu_source_freq)
                        CpuTelemetrySource.PROCESS_CPU -> stringResource(R.string.apex_telemetry_cpu_source_proc_app)
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = subSurfaceColor,
                        border = recessedBorder
                    ) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                            ),
                            modifier = Modifier.padding(
                                horizontal = MaterialTheme.spacing.sm,
                                vertical = MaterialTheme.spacing.xs
                            )
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = subSurfaceColor,
                border = recessedBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.spacing.md)
                ) {
                    val current = telemetry
                    if (current == null) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.apex_telemetry_ram_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (current.isLowMemory) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.apex_telemetry_ram_value,
                                            formatFileSize(current.usedRamBytes),
                                            formatFileSize(current.totalRamBytes)
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { current.usedRamRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(MaterialTheme.spacing.meterTrackHeight)
                                        .clip(MaterialTheme.shapes.small),
                                    color = if (current.isLowMemory) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    gapSize = MaterialTheme.spacing.none,
                                    drawStopIndicator = {}
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = LiquidGlassTokens.DEFAULT_SUBTLE_DIVIDER_ALPHA
                                )
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.apex_telemetry_cpu_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.apex_telemetry_cpu_cores,
                                            current.cpuUsagePercent,
                                            current.coreCount
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = {
                                        (current.cpuUsagePercent / LiquidGlassTokens.PERCENT_SCALE)
                                            .coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(MaterialTheme.spacing.meterTrackHeight)
                                        .clip(MaterialTheme.shapes.small),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    gapSize = MaterialTheme.spacing.none,
                                    drawStopIndicator = {}
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Half-width bottom-right Liquid Glass media card showing active music playback from YouTube Music,
 * Spotify, or any other active session, with transport controls and 1-tap permission access.
 */
@Composable
private fun NowPlayingMediaCard(
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumeTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val monitor = remember(context) { MediaPlaybackMonitor(context) }
    val mediaFlow = remember(monitor, resumeTick) { monitor.observe() }
    val media by mediaFlow.collectAsStateWithLifecycle(initialValue = ActiveMediaState())

    val cardContainerColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    val subSurfaceColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        isSubSurface = true
    )
    val recessedBorder = rememberRecessedGlassBorder()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = cardContainerColor,
                accentGlowColor = if (media.isPlaying) {
                    MaterialTheme.colorScheme.primary.copy(alpha = LiquidGlassTokens.MEDIA_TINT_ALPHA)
                } else {
                    Color.Transparent
                }
            ),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compactMode) MaterialTheme.spacing.md else MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_music_note),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(MaterialTheme.spacing.iconMd)
                    )
                    Text(
                        text = stringResource(R.string.apex_media_title),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val statusBadge = media.playerDisplayName
                    ?: if (media.isPlaying) {
                        stringResource(R.string.apex_media_playing_status)
                    } else if (media.hasTrackMetadata) {
                        stringResource(R.string.apex_media_paused_status)
                    } else {
                        null
                    }
                statusBadge?.let { badgeText ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier.then(
                            if (media.packageName != null) {
                                Modifier.clickable {
                                    monitor.buildOpenPlayerIntent(media.packageName)?.let { intent ->
                                        runCatching { context.startActivity(intent) }
                                    }
                                }
                            } else {
                                Modifier
                            }
                        )
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (media.isPlaying) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                                )
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(
                                horizontal = MaterialTheme.spacing.sm,
                                vertical = MaterialTheme.spacing.xs
                            )
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = subSurfaceColor,
                border = recessedBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (compactMode) MaterialTheme.spacing.sm else MaterialTheme.spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)
                ) {
                    val coverArt = media.albumArt
                    val coverBitmap = remember(coverArt) { coverArt?.asImageBitmap() }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier.size(MaterialTheme.spacing.miniArtworkSize)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (coverBitmap != null) {
                                Image(
                                    bitmap = coverBitmap,
                                    contentDescription = media.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.ic_music_note),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(MaterialTheme.spacing.iconLg)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs)
                    ) {
                        val headline = when {
                            media.hasTrackMetadata -> media.title.orEmpty()
                            media.isAudioActive -> stringResource(R.string.apex_media_audio_active_title)
                            else -> stringResource(R.string.apex_media_idle_title)
                        }
                        val subline = when {
                            media.hasTrackMetadata -> media.artist?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.apex_media_unknown_artist)
                            else -> stringResource(R.string.apex_media_idle_subtitle)
                        }
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = LiquidGlassTokens.SECONDARY_TEXT_ALPHA
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { monitor.skipPrevious() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_skip_previous_filled),
                                contentDescription = stringResource(R.string.apex_media_prev_cd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { monitor.togglePlayPause() }) {
                            Icon(
                                painter = painterResource(
                                    if (media.isPlaying) R.drawable.ic_pause_filled
                                    else R.drawable.ic_play_arrow_filled
                                ),
                                contentDescription = stringResource(R.string.apex_media_play_pause_cd),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { monitor.skipNext() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_skip_next_filled),
                                contentDescription = stringResource(R.string.apex_media_next_cd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomShowcaseCard(
    profileState: ApexProfileState,
    compactMode: Boolean,
    onHideWidget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showCropEditor by remember { mutableStateOf(false) }
    var previewSize by remember { mutableStateOf(IntSize.Zero) }

    val showcasePicker = rememberLauncherForActivityResult(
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
    val showcaseState = showcasePainter?.state?.collectAsStateWithLifecycle()?.value
    val hasShowcasePhoto = showcasePainter != null && showcaseState is AsyncImagePainter.State.Success

    if (showCropEditor && showcasePainter != null && profileState.customShowcasePath != null) {
        ShowcaseCropEditorDialog(
            painter = showcasePainter,
            initialScale = profileState.customShowcaseScale,
            initialOffsetX = profileState.customShowcaseOffsetX,
            initialOffsetY = profileState.customShowcaseOffsetY,
            initialFitMode = profileState.customShowcaseFitMode,
            onDismiss = { showCropEditor = false },
            onChangePhoto = {
                showCropEditor = false
                showcasePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClearPhoto = {
                ApexProfileManager.clearCustomShowcase()
                showCropEditor = false
            },
            onHideWidget = {
                showCropEditor = false
                onHideWidget()
            },
            onSave = { scale, offsetX, offsetY, fitMode ->
                ApexProfileManager.saveShowcaseTransform(scale, offsetX, offsetY, fitMode)
                showCropEditor = false
            }
        )
    }

    val emptyContainerColor = liquidGlassContainerColor(
        baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    val previewHeight = if (compactMode) {
        MaterialTheme.spacing.showcaseCompactHeight
    } else {
        MaterialTheme.spacing.showcaseHeight
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = previewHeight)
            .clip(MaterialTheme.shapes.extraLarge)
            .then(
                if (hasShowcasePhoto) {
                    Modifier
                } else {
                    Modifier.background(emptyContainerColor)
                }
            )
            .clickable {
                if (hasShowcasePhoto) {
                    showCropEditor = true
                } else {
                    showcasePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            }
            .onSizeChanged { previewSize = it },
        contentAlignment = Alignment.Center
    ) {
        if (hasShowcasePhoto && showcasePainter != null) {
            val fitMode = profileState.customShowcaseFitMode
            val appliedScale = if (fitMode) 1f else profileState.customShowcaseScale
            val tx = if (fitMode) 0f else profileState.customShowcaseOffsetX * previewSize.width
            val ty = if (fitMode) 0f else profileState.customShowcaseOffsetY * previewSize.height
            Image(
                painter = showcasePainter,
                contentDescription = stringResource(R.string.apex_showcase_title),
                contentScale = if (fitMode) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = appliedScale
                        scaleY = appliedScale
                        translationX = tx
                        translationY = ty
                    }
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_photo_library_outlined),
                contentDescription = stringResource(R.string.apex_showcase_pick_button),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(MaterialTheme.spacing.section)
            )
        }

        // Single floating circular button at TopEnd so changing photo is always obvious & 1-tap
        Surface(
            onClick = {
                showcasePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            shape = CircleShape,
            color = LiquidGlassTokens.NeutralGlassDark.copy(alpha = LiquidGlassTokens.FLOATING_CHIP_ALPHA),
            border = rememberRecessedGlassBorder(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(MaterialTheme.spacing.sm)
                .size(MaterialTheme.spacing.floatingIconSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_image_outlined),
                    contentDescription = stringResource(R.string.apex_showcase_change_button),
                    tint = Color.White,
                    modifier = Modifier.size(MaterialTheme.spacing.iconSm)
                )
            }
        }
    }
}

@Composable
private fun ShowcaseCropEditorDialog(
    painter: AsyncImagePainter,
    initialScale: Float,
    initialOffsetX: Float,
    initialOffsetY: Float,
    initialFitMode: Boolean,
    onDismiss: () -> Unit,
    onChangePhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onHideWidget: () -> Unit,
    onSave: (scale: Float, offsetX: Float, offsetY: Float, fitMode: Boolean) -> Unit,
) {
    var scale by remember { mutableFloatStateOf(initialScale.coerceIn(SHOWCASE_MIN_SCALE, SHOWCASE_MAX_SCALE)) }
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
                        .height(MaterialTheme.spacing.showcaseEditorHeight)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.large)
                            .onSizeChanged { frameSize = it }
                            .pointerInput(fitMode) {
                                if (!fitMode) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextScale = (scale * zoom).coerceIn(SHOWCASE_MIN_SCALE, SHOWCASE_MAX_SCALE)
                                        val maxNorm = SHOWCASE_BASE_PAN_LIMIT + (nextScale - 1f) / 2f
                                        val w = frameSize.width.coerceAtLeast(1).toFloat()
                                        val h = frameSize.height.coerceAtLeast(1).toFloat()
                                        scale = nextScale
                                        offsetX = (offsetX + pan.x / w).coerceIn(-maxNorm, maxNorm)
                                        offsetY = (offsetY + pan.y / h).coerceIn(-maxNorm, maxNorm)
                                    }
                                }
                            }
                    ) {
                        val appliedScale = if (fitMode) 1f else scale
                        val tx = if (fitMode) 0f else offsetX * frameSize.width
                        val ty = if (fitMode) 0f else offsetY * frameSize.height
                        Image(
                            painter = painter,
                            contentDescription = null,
                            contentScale = if (fitMode) ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = appliedScale
                                    scaleY = appliedScale
                                    translationX = tx
                                    translationY = ty
                                }
                        )
                        if (!fitMode) {
                            val gridColor = Color.White.copy(alpha = LiquidGlassTokens.CROP_GRID_ALPHA)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val thirdW = size.width / GRID_DIVISIONS
                                val thirdH = size.height / GRID_DIVISIONS
                                drawLine(gridColor, Offset(thirdW, 0f), Offset(thirdW, size.height))
                                drawLine(gridColor, Offset(thirdW * 2f, 0f), Offset(thirdW * 2f, size.height))
                                drawLine(gridColor, Offset(0f, thirdH), Offset(size.width, thirdH))
                                drawLine(gridColor, Offset(0f, thirdH * 2f), Offset(size.width, thirdH * 2f))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                ) {
                    Surface(
                        onClick = { fitMode = false },
                        shape = MaterialTheme.shapes.small,
                        color = if (!fitMode) MaterialTheme.colorScheme.primary.copy(
                            alpha = LiquidGlassTokens.SELECTED_PILL_ALPHA_DARK
                        ) else subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier
                            .weight(HALF_ROW_WEIGHT)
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
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        shape = MaterialTheme.shapes.small,
                        color = if (fitMode) MaterialTheme.colorScheme.primary.copy(
                            alpha = LiquidGlassTokens.SELECTED_PILL_ALPHA_DARK
                        ) else subSurfaceColor,
                        border = recessedBorder,
                        modifier = Modifier
                            .weight(HALF_ROW_WEIGHT)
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

                if (!fitMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
                    ) {
                        Text(
                            text = stringResource(R.string.apex_showcase_zoom_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = scale,
                            onValueChange = { next ->
                                scale = next
                                val maxNorm = SHOWCASE_BASE_PAN_LIMIT + (next - 1f) / 2f
                                offsetX = offsetX.coerceIn(-maxNorm, maxNorm)
                                offsetY = offsetY.coerceIn(-maxNorm, maxNorm)
                            },
                            valueRange = SHOWCASE_MIN_SCALE..SHOWCASE_MAX_SCALE,
                            modifier = Modifier.weight(HALF_ROW_WEIGHT)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
                ) {
                    TextButton(
                        onClick = onChangePhoto,
                        modifier = Modifier.weight(HALF_ROW_WEIGHT)
                    ) {
                        Text(text = stringResource(R.string.apex_showcase_change_button))
                    }
                    TextButton(
                        onClick = onClearPhoto,
                        modifier = Modifier.weight(HALF_ROW_WEIGHT)
                    ) {
                        Text(
                            text = stringResource(R.string.apex_showcase_clear_button),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    TextButton(
                        onClick = onHideWidget,
                        modifier = Modifier.weight(HALF_ROW_WEIGHT)
                    ) {
                        Text(text = stringResource(R.string.settings_launcher_home_right_widget_hidden))
                    }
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

private const val HALF_ROW_WEIGHT = 1f
private const val SHOWCASE_MIN_SCALE = 1f
private const val SHOWCASE_MAX_SCALE = 4f
private const val SHOWCASE_BASE_PAN_LIMIT = 0.5f
private const val GRID_DIVISIONS = 3f
