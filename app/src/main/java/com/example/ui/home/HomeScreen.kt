package com.example.ui.home

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AiWidgetCard
import com.example.data.BluetoothSpeakerStatus
import com.example.data.BuiltInTileAction
import com.example.data.ChannelVideoAlert
import com.example.data.ClimateWeatherState
import com.example.data.LauncherAppItem
import com.example.data.LauncherSettingsState
import com.example.data.NetworkStatus
import com.example.data.SpeedTestState
import com.example.data.UserProfileMode
import com.example.ui.components.CleanYourTvMotion
import com.example.ui.components.ColorLoopIcon
import com.example.ui.components.PartyGlowFrame
import com.example.ui.components.SpeedTestGaugeIcon
import com.example.ui.components.cleanYourTvGlassOverlay
import com.example.ui.components.rememberPartyGlowFrame
import com.example.ui.theme.LocalBlindHighContrast
import com.example.ui.theme.LocalLauncherAccentColor
import com.example.ui.theme.TvFocusWhite
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import com.example.viewmodel.ClockHudState
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Dual-Tier Hyper Tv launcher Home Screen powered by CleanYourTV 3.6.0 Smooth Engine:
 * - High-End Mode: Sleek compact concentric dock tiles, CleanYourTV spring focus glide + GlassView specular sheen,
 *   synchronized Party Mode glowing rims around ALL dock icons & top HUD/mode pills, AI & Climate widgets.
 * - Low-End / Safe Mode: Pure CleanYourTV 3.6.0 ultra-minimalist Home layout (light frosted glass dock band,
 *   clean essential pills, critically damped 90ms zero-bounce focus glide, zero shader lag on 1-2 GB RAM TVs).
 */
@Composable
fun HomeScreen(
    clockHud: ClockHudState,
    climateWeather: ClimateWeatherState,
    bluetoothStatus: BluetoothSpeakerStatus,
    channelAlert: ChannelVideoAlert?,
    networkStatus: NetworkStatus,
    speedTestState: SpeedTestState,
    settings: LauncherSettingsState,
    isSettingsOpen: Boolean,
    focusEnabled: Boolean,
    lowRamSafe: Boolean = false,
    audioBeatLevel: Float = 0f,
    focusedAccentColor: Color = Color.White,
    numberBufferHud: String? = null,
    tvApps: List<LauncherAppItem>,
    focusedApp: LauncherAppItem?,
    bannerProvider: (String) -> Bitmap?,
    iconProvider: (String) -> Bitmap?,
    onAppFocused: (LauncherAppItem) -> Unit,
    onAppClicked: (LauncherAppItem) -> Unit,
    onSpeakFocus: (String) -> Unit,
    onOpenGeminiWindow: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onTogglePartyMode: (Boolean) -> Unit,
    onToggleCinematicMode: (Boolean) -> Unit,
    onToggleMusicMode: (Boolean) -> Unit,
    onOpenMobileControl: () -> Unit,
    onOpenChannelAlert: (ChannelVideoAlert) -> Unit,
    onDismissChannelAlert: () -> Unit,
    onDismissAiWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isElderly = settings.userProfile == UserProfileMode.ELDERLY
    val isBlindBw = LocalBlindHighContrast.current
    val topBarFocusRequester = remember { FocusRequester() }
    val quickRowFocusRequester = remember { FocusRequester() }
    val firstTileFocusRequester = remember { FocusRequester() }

    // Low-End Safe Mode renders the pure ultra-clean CleanYourTV 3.6.0 minimal UI (hiding extra quick switch bar)
    val hasQuickRow = !lowRamSafe && (settings.showPartyModeSwitchHud || settings.showCinematicMusicSwitches)

    // Synchronized Party Mode / Edge Signal lighting wrapping dock icons + top HUD/mode pills
    val partyGlow = rememberPartyGlowFrame(
        partyModeEnabled = settings.partyModeEnabled,
        signalMode = settings.edgeSignalMode,
        style = settings.edgeLightingStyle,
        focusedAccentColor = focusedAccentColor,
        customRainbowHue = settings.rainbowHueDegrees,
        lowRamSafe = lowRamSafe,
        beatLevel = audioBeatLevel
    )

    val iconFlowProgress = if (settings.iconFlowingEffectEnabled && !lowRamSafe && !isBlindBw) {
        val flowTransition = rememberInfiniteTransition(label = "icon_flow_shimmer")
        val progress by flowTransition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "icon_flow_progress"
        )
        progress
    } else {
        -1f
    }

    LaunchedEffect(focusEnabled, tvApps.isNotEmpty()) {
        if (focusEnabled && tvApps.isNotEmpty()) {
            delay(40L)
            runCatching { firstTileFocusRequester.requestFocus() }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .focusProperties { canFocus = focusEnabled }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                horizontal = if (isElderly) 34.dp else 44.dp,
                vertical = 18.dp
            )
    ) {
        val isWideTv = maxWidth >= 680.dp
        // Sleeker, smaller app icons: default 6 columns on wide TV (configurable 5..7)
        val configuredCols = settings.dockColumns.coerceIn(5, 7)
        val gridColumns = when {
            !isWideTv -> 3
            isElderly -> minOf(configuredCols, 4)
            lowRamSafe -> configuredCols.coerceAtLeast(6)
            else -> configuredCols
        }

        val dockBgAlpha = when {
            isBlindBw -> (settings.dockOpacityPercent.coerceIn(30, 100) / 100f) * 0.78f
            lowRamSafe -> (settings.dockOpacityPercent.coerceIn(30, 100) / 100f) * 0.36f
            else -> (settings.dockOpacityPercent.coerceIn(30, 100) / 100f) * 0.44f
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP HUD BAR (Clock + Climate on Left, Compact CleanYourTV Pills on Right)
            val topDownTarget = if (hasQuickRow) quickRowFocusRequester else firstTileFocusRequester
            TopHudRow(
                clockHud = clockHud,
                climateWeather = climateWeather,
                networkStatus = networkStatus,
                speedTestState = speedTestState,
                showClockHud = settings.showClockHudCard,
                showClimateWidget = settings.showClimateWidget && !lowRamSafe,
                showGeminiWidget = settings.showGeminiWidget,
                showSpeedTestHud = settings.showSpeedTestHud && !lowRamSafe,
                isSettingsOpen = isSettingsOpen,
                focusEnabled = focusEnabled,
                lowRamSafe = lowRamSafe,
                partyGlow = partyGlow,
                colorLoopEnabled = settings.customIconColorLoopEnabled && !lowRamSafe,
                isWideTv = isWideTv,
                isElderly = isElderly,
                topBarEntryRequester = topBarFocusRequester,
                downFocusTarget = topDownTarget,
                onSpeakFocus = onSpeakFocus,
                onOpenSearch = onOpenSearch,
                onOpenGeminiWindow = onOpenGeminiWindow,
                onOpenSpeedTest = onOpenSpeedTest,
                onOpenWifi = onOpenWifi,
                onOpenSettings = onOpenSettings
            )

            // 1B. Quick Mode Switch Row (High-End Mode — wrapped with Party Mode lighting glow when active!)
            if (hasQuickRow) {
                Spacer(modifier = Modifier.height(8.dp))
                var assignedQuickEntry = false
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (settings.showPartyModeSwitchHud) {
                        val isFirstQuick = !assignedQuickEntry
                        assignedQuickEntry = true
                        QuickModeSwitchPill(
                            label = if (settings.partyModeEnabled) "Party Mode: ON" else "Party Mode",
                            icon = Icons.Rounded.Nightlife,
                            active = settings.partyModeEnabled,
                            focusEnabled = focusEnabled,
                            lowRamSafe = lowRamSafe,
                            partyGlow = partyGlow,
                            phaseIndex = 0,
                            onFocused = { onSpeakFocus("Party Mode ${if (settings.partyModeEnabled) "ON" else "OFF"}") },
                            onClick = { onTogglePartyMode(!settings.partyModeEnabled) },
                            modifier = Modifier
                                .then(if (isFirstQuick) Modifier.focusRequester(quickRowFocusRequester) else Modifier)
                                .focusProperties {
                                    up = topBarFocusRequester
                                    down = firstTileFocusRequester
                                }
                                .testTag("home_party_mode_switch")
                        )
                    }
                    if (settings.showCinematicMusicSwitches) {
                        val isFirstCinematic = !assignedQuickEntry
                        assignedQuickEntry = true
                        QuickModeSwitchPill(
                            label = if (settings.cinematicModeEnabled) "Cinematic AI: ON" else "Cinematic AI",
                            icon = Icons.Rounded.Movie,
                            active = settings.cinematicModeEnabled,
                            focusEnabled = focusEnabled,
                            lowRamSafe = lowRamSafe,
                            partyGlow = partyGlow,
                            phaseIndex = 1,
                            onFocused = { onSpeakFocus("Cinematic Mode") },
                            onClick = { onToggleCinematicMode(!settings.cinematicModeEnabled) },
                            modifier = Modifier
                                .then(if (isFirstCinematic) Modifier.focusRequester(quickRowFocusRequester) else Modifier)
                                .focusProperties {
                                    up = topBarFocusRequester
                                    down = firstTileFocusRequester
                                }
                                .testTag("home_cinematic_switch")
                        )
                        QuickModeSwitchPill(
                            label = if (settings.musicModeEnabled) "Music AI: ON" else "Music AI",
                            icon = Icons.Rounded.MusicNote,
                            active = settings.musicModeEnabled,
                            focusEnabled = focusEnabled,
                            lowRamSafe = lowRamSafe,
                            partyGlow = partyGlow,
                            phaseIndex = 2,
                            onFocused = { onSpeakFocus("Music Mode") },
                            onClick = { onToggleMusicMode(!settings.musicModeEnabled) },
                            modifier = Modifier
                                .focusProperties {
                                    up = topBarFocusRequester
                                    down = firstTileFocusRequester
                                }
                                .testTag("home_music_switch")
                        )
                        QuickModeSwitchPill(
                            label = if (bluetoothStatus.isSpeakerConnected) bluetoothStatus.connectedDeviceName else "BT Speaker & Mobile",
                            icon = if (bluetoothStatus.isSpeakerConnected) Icons.Rounded.Speaker else Icons.Rounded.Bluetooth,
                            active = bluetoothStatus.isSpeakerConnected,
                            focusEnabled = focusEnabled,
                            lowRamSafe = lowRamSafe,
                            partyGlow = partyGlow,
                            phaseIndex = 0,
                            onFocused = { onSpeakFocus("Bluetooth speaker and mobile remote") },
                            onClick = onOpenMobileControl,
                            modifier = Modifier
                                .focusProperties {
                                    up = topBarFocusRequester
                                    down = firstTileFocusRequester
                                }
                                .testTag("home_bluetooth_pill")
                        )
                    }
                }
            }

            // Live Accessibility Number Shortcut HUD Pill (0-9 / 00)
            if (!numberBufferHud.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.testTag("home_number_shortcut_hud")
                ) {
                    Text(
                        text = "SHORTCUT KEY: $numberBufferHud",
                        color = Color.Black,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }

            // 1C. Mandatory Channel New Video / Short Upload Live Alert Banner
            if (channelAlert != null && !lowRamSafe) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xE8121212),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .testTag("home_channel_upload_alert")
                ) {
                    Row(
                        modifier = Modifier
                            .clickable(enabled = focusEnabled) { onOpenChannelAlert(channelAlert) }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "New Channel Upload",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${if (channelAlert.isShort) "NEW SHORT" else "NEW VIDEO"} • TRUCKER OF WELL ROXX",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = channelAlert.title,
                                color = Color(0xFFE5E5E5),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismissChannelAlert,
                            enabled = focusEnabled,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss alert",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Optional Pinned AI Widget Card (High-End Mode)
            if (settings.pinnedAiWidget != null && !lowRamSafe) {
                Spacer(modifier = Modifier.height(6.dp))
                PinnedAiWidgetBanner(
                    widget = settings.pinnedAiWidget,
                    focusEnabled = focusEnabled,
                    onClick = onOpenAiStudio,
                    onDismiss = onDismissAiWidget,
                    modifier = Modifier.widthIn(max = 400.dp)
                )
            }

            // Generous CleanYourTV breathing space so the 140 wallpapers truly shine
            Spacer(modifier = Modifier.weight(if (lowRamSafe) 1.35f else 1.15f, fill = true))

            // 2. CLEAN FOCUSED APP HERO TITLE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = focusedApp?.label ?: stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = when {
                            isElderly -> 38.sp
                            isWideTv -> 32.sp
                            else -> 24.sp
                        },
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-0.5).sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("focused_app_title")
                )
                if (lowRamSafe) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x44FFFFFF),
                        border = BorderStroke(1.dp, Color(0x40FFFFFF))
                    ) {
                        Text(
                            text = "CLEANYOURTV SAFE MODE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            color = Color.White.copy(alpha = 0.90f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // 3. SLEEK CONCENTRIC FROSTED TV APP DOCK (CleanYourTV DockDecoration geometry & smaller sleeker icons)
            val dockModifier = Modifier
                .fillMaxWidth()
                .weight(if (lowRamSafe) 0.78f else 0.86f, fill = true)

            Box(
                modifier = dockModifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (lowRamSafe && !isBlindBw) {
                            // Exact CleanYourTV 3.6.0 DockDecoration light glass band gradient
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x28FFFFFF),
                                    Color(0x10FFFFFF)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0B0E18).copy(alpha = dockBgAlpha),
                                    Color(0xFF06080F).copy(alpha = (dockBgAlpha + 0.10f).coerceAtMost(0.92f))
                                )
                            )
                        }
                    )
                    .border(
                        width = if (isBlindBw) 1.6.dp else 1.dp,
                        color = if (lowRamSafe && !isBlindBw) Color(0x38FFFFFF) else Color.White.copy(alpha = if (isBlindBw) 0.50f else 0.22f),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tv_app_dock_grid")
                ) {
                    val tileUpTarget = if (hasQuickRow) quickRowFocusRequester else topBarFocusRequester
                    itemsIndexed(tvApps, key = { _, app -> app.id }) { index, app ->
                        val staggeredFlow = if (iconFlowProgress >= 0f) {
                            ((iconFlowProgress + index * 0.14f) % 1.7f) - 0.35f
                        } else -1f
                        TvBannerAppTile(
                            app = app,
                            isCurrentlySelected = focusedApp?.id == app.id,
                            focusEnabled = focusEnabled,
                            lowRamSafe = lowRamSafe,
                            partyGlow = partyGlow,
                            phaseIndex = index,
                            colorLoopEnabled = settings.customIconColorLoopEnabled && !lowRamSafe,
                            iconFlowEnabled = settings.iconFlowingEffectEnabled && !lowRamSafe,
                            flowProgress = staggeredFlow,
                            isBlindStrict = settings.userProfile == UserProfileMode.BLIND_ASSIST,
                            isElderly = isElderly,
                            bannerBitmap = if (app.isBuiltInUtility) null else remember(app.packageName) {
                                bannerProvider(app.packageName)
                            },
                            iconBitmap = if (app.isBuiltInUtility) null else remember(app.packageName) {
                                iconProvider(app.packageName)
                            },
                            onFocused = { onAppFocused(app) },
                            onClick = {
                                onAppFocused(app)
                                onAppClicked(app)
                            },
                            modifier = Modifier
                                .then(if (index == 0) Modifier.focusRequester(firstTileFocusRequester) else Modifier)
                                .then(
                                    if (index < gridColumns) {
                                        Modifier.focusProperties { up = tileUpTarget }
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickModeSwitchPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    phaseIndex: Int,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe),
        label = "quick_mode_scale"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(34.dp)
            .clip(CircleShape)
            .background(
                when {
                    isFocused -> Color.White
                    active -> Color(0xE0262626)
                    else -> Color(0xAA0E121D)
                }
            )
            .border(
                width = if (isFocused || active) 1.6.dp else 1.dp,
                color = if (isFocused || active) Color.White else Color.White.copy(alpha = 0.28f),
                shape = CircleShape
            )
            .cleanYourTvGlassOverlay(
                isFocused = isFocused,
                cornerRadius = 17.dp,
                partyGlow = partyGlow,
                phaseIndex = phaseIndex,
                lowRamSafe = lowRamSafe
            )
            .onFocusChanged { if (it.isFocused && focusEnabled) onFocused() }
            .clickable(enabled = focusEnabled, interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) Color.Black else Color.White,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (active || isFocused) FontWeight.Bold else FontWeight.Medium,
            color = if (isFocused) Color.Black else Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TopHudRow(
    clockHud: ClockHudState,
    climateWeather: ClimateWeatherState,
    networkStatus: NetworkStatus,
    speedTestState: SpeedTestState,
    showClockHud: Boolean,
    showClimateWidget: Boolean,
    showGeminiWidget: Boolean,
    showSpeedTestHud: Boolean,
    isSettingsOpen: Boolean,
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    colorLoopEnabled: Boolean,
    isWideTv: Boolean,
    isElderly: Boolean,
    topBarEntryRequester: FocusRequester,
    downFocusTarget: FocusRequester,
    onSpeakFocus: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenGeminiWindow: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSettings: () -> Unit
) {
    if (isWideTv) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (showClockHud) {
                ClockDateHudBlock(
                    clockHud = clockHud,
                    climateWeather = climateWeather,
                    showClimateWidget = showClimateWidget,
                    partyGlow = partyGlow,
                    lowRamSafe = lowRamSafe,
                    isWideTv = true,
                    isElderly = isElderly
                )
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }
            TopRightPillControls(
                networkStatus = networkStatus,
                speedTestState = speedTestState,
                showGeminiWidget = showGeminiWidget,
                showSpeedTestHud = showSpeedTestHud,
                isSettingsOpen = isSettingsOpen,
                focusEnabled = focusEnabled,
                lowRamSafe = lowRamSafe,
                partyGlow = partyGlow,
                colorLoopEnabled = colorLoopEnabled,
                topBarEntryRequester = topBarEntryRequester,
                downFocusTarget = downFocusTarget,
                onSpeakFocus = onSpeakFocus,
                onOpenSearch = onOpenSearch,
                onOpenGeminiWindow = onOpenGeminiWindow,
                onOpenSpeedTest = onOpenSpeedTest,
                onOpenWifi = onOpenWifi,
                onOpenSettings = onOpenSettings
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showClockHud) {
                ClockDateHudBlock(
                    clockHud = clockHud,
                    climateWeather = climateWeather,
                    showClimateWidget = showClimateWidget,
                    partyGlow = partyGlow,
                    lowRamSafe = lowRamSafe,
                    isWideTv = false,
                    isElderly = isElderly
                )
            }
            TopRightPillControls(
                networkStatus = networkStatus,
                speedTestState = speedTestState,
                showGeminiWidget = showGeminiWidget,
                showSpeedTestHud = showSpeedTestHud,
                isSettingsOpen = isSettingsOpen,
                focusEnabled = focusEnabled,
                lowRamSafe = lowRamSafe,
                partyGlow = partyGlow,
                colorLoopEnabled = colorLoopEnabled,
                topBarEntryRequester = topBarEntryRequester,
                downFocusTarget = downFocusTarget,
                onSpeakFocus = onSpeakFocus,
                onOpenSearch = onOpenSearch,
                onOpenGeminiWindow = onOpenGeminiWindow,
                onOpenSpeedTest = onOpenSpeedTest,
                onOpenWifi = onOpenWifi,
                onOpenSettings = onOpenSettings
            )
        }
    }
}

@Composable
private fun ClockDateHudBlock(
    clockHud: ClockHudState,
    climateWeather: ClimateWeatherState,
    showClimateWidget: Boolean,
    partyGlow: PartyGlowFrame,
    lowRamSafe: Boolean,
    isWideTv: Boolean,
    isElderly: Boolean
) {
    Column(modifier = Modifier.testTag("hud_clock_block")) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = clockHud.greeting,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.2.sp
                ),
                color = Color(0xCCFFFFFF)
            )
            if (showClimateWidget) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x88141824))
                        .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                        .cleanYourTvGlassOverlay(
                            isFocused = false,
                            cornerRadius = 12.dp,
                            partyGlow = partyGlow,
                            phaseIndex = 2,
                            lowRamSafe = lowRamSafe
                        )
                        .testTag("hud_climate_widget")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = "Climate",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        val tempText = if (climateWeather.temperatureC != null) {
                            "${climateWeather.temperatureC}°C • ${climateWeather.conditionLabel}"
                        } else {
                            climateWeather.conditionLabel
                        }
                        Text(
                            text = tempText,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = clockHud.timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = when {
                        isElderly -> 50.sp
                        isWideTv -> 46.sp
                        else -> 36.sp
                    },
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1.5).sp
                ),
                color = Color.White
            )
            if (clockHud.amPmText.isNotBlank()) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = clockHud.amPmText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color(0xCCFFFFFF),
                    modifier = Modifier.padding(bottom = 7.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .padding(bottom = 7.dp)
                    .width(1.dp)
                    .height(22.dp)
                    .background(Color(0x55FFFFFF))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = clockHud.dateText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (isElderly) 15.sp else 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.5.sp
                ),
                color = Color(0xCCFFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun TopRightPillControls(
    networkStatus: NetworkStatus,
    speedTestState: SpeedTestState,
    showGeminiWidget: Boolean,
    showSpeedTestHud: Boolean,
    isSettingsOpen: Boolean,
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    colorLoopEnabled: Boolean,
    topBarEntryRequester: FocusRequester,
    downFocusTarget: FocusRequester,
    onSpeakFocus: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenGeminiWindow: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularHudIconButton(
            icon = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.hud_search_mobile_cd),
            focusEnabled = focusEnabled,
            lowRamSafe = lowRamSafe,
            partyGlow = partyGlow,
            phaseIndex = 0,
            colorLoopEnabled = colorLoopEnabled,
            phaseOffsetDegrees = 20f,
            onFocused = { onSpeakFocus("Search apps") },
            onClick = {
                onSpeakFocus("Opening Search")
                onOpenSearch()
            },
            modifier = Modifier
                .focusRequester(topBarEntryRequester)
                .focusProperties { down = downFocusTarget }
                .testTag("hud_top_search_circle")
        )

        if (showGeminiWidget) {
            CleanHudPillButton(
                focusEnabled = focusEnabled,
                lowRamSafe = lowRamSafe,
                partyGlow = partyGlow,
                phaseIndex = 1,
                onFocused = { onSpeakFocus("Google Gemini Active") },
                onClick = {
                    onSpeakFocus("Opening Google Gemini")
                    onOpenGeminiWindow()
                },
                modifier = Modifier
                    .focusProperties { down = downFocusTarget }
                    .testTag("hud_ai_pill")
            ) { focused ->
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (focused) Color.Black else Color(0xFF56CCF2))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Google Gemini",
                    tint = if (focused) Color.Black else Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Gemini Live",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (focused) Color.Black else Color.White,
                    maxLines = 1
                )
            }
        }

        if (showSpeedTestHud) {
            CleanHudPillButton(
                focusEnabled = focusEnabled,
                lowRamSafe = lowRamSafe,
                partyGlow = partyGlow,
                phaseIndex = 2,
                onFocused = { onSpeakFocus("Internet Speedtest") },
                onClick = {
                    onSpeakFocus("Opening Speedtest")
                    onOpenSpeedTest()
                },
                modifier = Modifier
                    .focusProperties { down = downFocusTarget }
                    .testTag("hud_speedtest_pill")
            ) { focused ->
                SpeedTestGaugeIcon(
                    mbps = speedTestState.liveMbps,
                    isTesting = speedTestState.isRunning,
                    size = 19.dp
                )
                val speedLabel = when {
                    speedTestState.isRunning -> "${speedTestState.liveMbps.toInt()} Mbps"
                    speedTestState.downloadMbps != null ->
                        String.format(Locale.US, "%.0f Mbps", speedTestState.downloadMbps)
                    else -> null
                }
                if (speedLabel != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = speedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (focused) Color.Black else Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        CleanHudPillButton(
            focusEnabled = focusEnabled,
            lowRamSafe = lowRamSafe,
            partyGlow = partyGlow,
            phaseIndex = 0,
            onFocused = { onSpeakFocus("Wi-Fi ${networkStatus.transportLabel}") },
            onClick = {
                onSpeakFocus("Opening Wi-Fi Settings")
                onOpenWifi()
            },
            modifier = Modifier
                .focusProperties { down = downFocusTarget }
                .testTag("hud_wifi_pill")
        ) { focused ->
            val wifiIcon = when {
                !networkStatus.isConnected -> Icons.Rounded.WifiOff
                networkStatus.transportLabel == "Ethernet" -> Icons.Rounded.SettingsEthernet
                else -> Icons.Rounded.Wifi
            }
            Icon(
                imageVector = wifiIcon,
                contentDescription = networkStatus.transportLabel,
                tint = if (focused) Color.Black else Color.White,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = networkStatus.transportLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (focused) Color.Black else Color.White,
                maxLines = 1
            )
        }

        SettingsHudPill(
            isActive = isSettingsOpen,
            focusEnabled = focusEnabled,
            lowRamSafe = lowRamSafe,
            partyGlow = partyGlow,
            onFocused = { onSpeakFocus("Settings") },
            onClick = {
                onSpeakFocus("Opening Settings")
                onOpenSettings()
            },
            modifier = Modifier
                .focusProperties { down = downFocusTarget }
                .testTag("hud_settings_pill")
        )
    }
}

@Composable
private fun CleanHudPillButton(
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    phaseIndex: Int,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe),
        label = "clean_hud_pill_scale"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(40.dp)
            .clip(CircleShape)
            .background(
                if (isFocused) Color.White
                else if (lowRamSafe) Color(0x28FFFFFF)
                else Color(0xBB101522)
            )
            .border(
                width = if (isFocused) 2.2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.34f),
                shape = CircleShape
            )
            .cleanYourTvGlassOverlay(
                isFocused = isFocused,
                cornerRadius = 20.dp,
                partyGlow = partyGlow,
                phaseIndex = phaseIndex,
                lowRamSafe = lowRamSafe
            )
            .onFocusChanged { if (it.isFocused && focusEnabled) onFocused() }
            .clickable(
                enabled = focusEnabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content(isFocused)
    }
}

@Composable
private fun CircularHudIconButton(
    icon: ImageVector,
    contentDescription: String,
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    phaseIndex: Int,
    colorLoopEnabled: Boolean,
    phaseOffsetDegrees: Float,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe),
        label = "hud_circle_scale"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(40.dp)
            .clip(CircleShape)
            .background(
                if (isFocused) Color.White
                else if (lowRamSafe) Color(0x28FFFFFF)
                else Color(0xBB101522)
            )
            .border(
                width = if (isFocused) 2.2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.34f),
                shape = CircleShape
            )
            .cleanYourTvGlassOverlay(
                isFocused = isFocused,
                cornerRadius = 20.dp,
                partyGlow = partyGlow,
                phaseIndex = phaseIndex,
                lowRamSafe = lowRamSafe
            )
            .onFocusChanged { if (it.isFocused && focusEnabled) onFocused() }
            .clickable(
                enabled = focusEnabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isFocused || !colorLoopEnabled) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) Color.Black else Color.White,
                modifier = Modifier.size(18.dp)
            )
        } else {
            ColorLoopIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                enabled = true,
                size = 18.dp,
                phaseOffsetDegrees = phaseOffsetDegrees,
                fallbackTint = Color.White
            )
        }
    }
}

@Composable
private fun SettingsHudPill(
    isActive: Boolean,
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val lit = isFocused || isActive
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe),
        label = "settings_pill_scale"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(40.dp)
            .clip(CircleShape)
            .background(
                if (lit) Color.White
                else if (lowRamSafe) Color(0x28FFFFFF)
                else Color(0xBB101522)
            )
            .border(
                width = if (lit) 2.2.dp else 1.dp,
                color = if (lit) Color.White else Color.White.copy(alpha = 0.34f),
                shape = CircleShape
            )
            .cleanYourTvGlassOverlay(
                isFocused = isFocused,
                cornerRadius = 20.dp,
                partyGlow = partyGlow,
                phaseIndex = 2,
                lowRamSafe = lowRamSafe
            )
            .onFocusChanged { if (it.isFocused && focusEnabled) onFocused() }
            .clickable(
                enabled = focusEnabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.hud_settings),
            tint = if (lit) Color.Black else Color.White,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.hud_settings),
            style = MaterialTheme.typography.labelLarge,
            color = if (lit) Color.Black else Color.White
        )
    }
}

@Composable
private fun TvBannerAppTile(
    app: LauncherAppItem,
    isCurrentlySelected: Boolean,
    focusEnabled: Boolean,
    lowRamSafe: Boolean,
    partyGlow: PartyGlowFrame,
    phaseIndex: Int,
    colorLoopEnabled: Boolean,
    iconFlowEnabled: Boolean,
    flowProgress: Float,
    isBlindStrict: Boolean,
    isElderly: Boolean,
    bannerBitmap: Bitmap?,
    iconBitmap: Bitmap?,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val highlighted = isFocused || isCurrentlySelected

    val targetScale = when {
        !isFocused -> 1f
        lowRamSafe -> CleanYourTvMotion.LOW_END_FOCUS_SCALE
        else -> CleanYourTvMotion.HIGH_END_FOCUS_SCALE
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe),
        label = "tile_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color.White
            isBlindStrict -> Color(0x99FFFFFF)
            else -> Color(0x30FFFFFF)
        },
        animationSpec = tween(durationMillis = if (lowRamSafe) CleanYourTvMotion.REDUCED_MS else 160),
        label = "tile_border"
    )

    val titleStyle = if (isElderly || isBlindStrict) {
        MaterialTheme.typography.titleMedium
    } else {
        MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, lineHeight = 16.sp)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.linearGradient(
                    colors = if (isFocused && isBlindStrict) {
                        listOf(Color.Black, Color.Black)
                    } else {
                        listOf(Color(0xFF181C28), Color(0xFF0C0F18))
                    }
                )
            )
            .border(
                width = when {
                    isBlindStrict && isFocused -> 3.5.dp
                    isFocused -> 2.4.dp
                    isBlindStrict -> 1.5.dp
                    else -> 1.dp
                },
                color = borderColor,
                shape = RoundedCornerShape(15.dp)
            )
            .cleanYourTvGlassOverlay(
                isFocused = isFocused,
                cornerRadius = 15.dp,
                partyGlow = partyGlow,
                phaseIndex = phaseIndex,
                lowRamSafe = lowRamSafe
            )
            .onFocusChanged { if (it.isFocused && focusEnabled) onFocused() }
            .clickable(
                enabled = focusEnabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("tv_tile_${app.id}")
    ) {
        when {
            bannerBitmap != null && !isBlindStrict -> {
                Image(
                    bitmap = bannerBitmap.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            app.isBuiltInUtility -> {
                val tileIcon = builtInIconFor(app.builtInAction)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ColorLoopIcon(
                            imageVector = tileIcon,
                            contentDescription = app.label,
                            enabled = !isBlindStrict && colorLoopEnabled && highlighted,
                            size = 19.dp,
                            fallbackTint = Color.White
                        )
                    }
                    Text(
                        text = app.label,
                        style = titleStyle,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isElderly) 42.dp else 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E2230))
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap.asImageBitmap(),
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(7.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Tv,
                                contentDescription = app.label,
                                tint = TvFocusWhite,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Text(
                        text = app.label,
                        style = titleStyle,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Smooth Monochrome App Icon Flowing Effect (CleanYourTV glass sheen sweep, High-End only)
        if (iconFlowEnabled && !isBlindStrict && flowProgress >= 0f) {
            val sheenAlpha = if (isFocused) 0.24f else 0.11f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = sheenAlpha),
                                Color.Transparent
                            ),
                            start = Offset(flowProgress * 420f - 120f, 0f),
                            end = Offset(flowProgress * 420f + 100f, 200f)
                        )
                    )
            )
        }
    }
}

@Composable
private fun PinnedAiWidgetBanner(
    widget: AiWidgetCard,
    focusEnabled: Boolean,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalLauncherAccentColor.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = focusEnabled, onClick = onClick)
            .testTag("pinned_ai_widget_card"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xCC121622),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = widget.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    enabled = focusEnabled,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Unpin AI widget",
                        tint = TvTextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            widget.lines.take(2).forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TvTextPrimary.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun builtInIconFor(action: BuiltInTileAction): ImageVector = when (action) {
    BuiltInTileAction.SMARTTUBE_CINEMA -> Icons.Rounded.PlayCircleFilled
    BuiltInTileAction.BUTTON_MAPPER -> Icons.Rounded.Gamepad
    BuiltInTileAction.FILE_BROWSER -> Icons.Rounded.FolderOpen
    BuiltInTileAction.VIDEO_PLAYER -> Icons.Rounded.PlayCircleFilled
    BuiltInTileAction.TV_CLEANER -> Icons.Rounded.CleaningServices
    BuiltInTileAction.APP_HUB -> Icons.Rounded.Storefront
    BuiltInTileAction.WALLPAPERS -> Icons.Rounded.Wallpaper
    BuiltInTileAction.VOICE_SEARCH -> Icons.Rounded.Mic
    BuiltInTileAction.DEBLOATER -> Icons.Rounded.Shield
    BuiltInTileAction.MOBILE_CONTROL -> Icons.Rounded.PhoneAndroid
    BuiltInTileAction.NONE -> Icons.Rounded.Tv
}
