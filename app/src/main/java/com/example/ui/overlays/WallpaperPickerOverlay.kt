package com.example.ui.overlays

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.AmbientSoundProfile
import com.example.data.CleanYourTvWallpapers
import com.example.data.WallpaperPreset
import com.example.ui.components.CleanYourTvMotion
import com.example.ui.components.TvDpadSlider
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvEmeraldAccent
import com.example.ui.theme.TvFocusWhite
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvTextPrimary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * TV-Native CleanYourTV 140-Wallpaper Gallery & Live Video Picker:
 * - All top action buttons use high-contrast single-node TV focus pills (fixes focus skip/contrast bug)
 * - Live Wallpaper Sound volume uses TV-native TvDpadSlider (Left/Right adjust, Up/Down never traps focus)
 * - Horizontal 28-theme CleanYourTV filter strip for fast browsing of all 140 offline wallpapers
 * - Coil thumbnail downsampling (420x236) for silky 60fps scrolling on low-RAM Android TV boxes
 */
@Composable
fun WallpaperPickerOverlay(
    selectedWallpaperId: String,
    liveSoundEnabled: Boolean,
    liveVolume: Float,
    onSelectWallpaper: (String) -> Unit,
    onRemoveWallpaper: () -> Unit,
    onApplyDefaultWallpaper: () -> Unit,
    onSelectLiveVideoWallpaper: (String) -> Unit,
    onToggleLiveSound: (Boolean) -> Unit,
    onChangeLiveVolume: (Float) -> Unit,
    onOpenAiWallpaperStudio: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        CleanYourTvWallpapers.ensureLoaded(context.applicationContext)
    }

    val themeGroups = remember(CleanYourTvWallpapers.all.size) {
        CleanYourTvWallpapers.themeGroups()
    }
    var selectedThemeId by rememberSaveable { mutableStateOf(CleanYourTvWallpapers.THEME_ALL) }
    val filteredWallpapers = remember(selectedThemeId, CleanYourTvWallpapers.all.size) {
        CleanYourTvWallpapers.filterByTheme(selectedThemeId)
    }
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(50L)
        runCatching { initialFocus.requestFocus() }
    }

    val liveVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onSelectLiveVideoWallpaper(uri.toString())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06080F))
            .focusGroup()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0E121D),
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.24f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. TV-Focusable Top Header & Action Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WallpaperTvPillButton(
                            label = "Back",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            onClick = onClose,
                            modifier = Modifier
                                .focusRequester(initialFocus)
                                .testTag("wallpaper_back_button")
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.wallpaper_picker_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${CleanYourTvWallpapers.all.size} CleanYourTV Wallpapers • 28 Themes • 4K Live Video",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB5C0D0)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WallpaperTvPillButton(
                            label = "Remove",
                            icon = Icons.Rounded.DeleteOutline,
                            onClick = onRemoveWallpaper,
                            modifier = Modifier.testTag("wallpaper_remove_button")
                        )
                        WallpaperTvPillButton(
                            label = "Default",
                            icon = Icons.Rounded.Restore,
                            onClick = onApplyDefaultWallpaper,
                            modifier = Modifier.testTag("wallpaper_default_button")
                        )
                        WallpaperTvPillButton(
                            label = "4K Live Video",
                            icon = Icons.Rounded.VideoLibrary,
                            onClick = { liveVideoPicker.launch(arrayOf("video/*")) },
                            modifier = Modifier.testTag("wallpaper_pick_live_video_button")
                        )
                        WallpaperTvPillButton(
                            label = "AI Wallpaper",
                            icon = Icons.Rounded.AutoAwesome,
                            highlighted = true,
                            onClick = onOpenAiWallpaperStudio,
                            modifier = Modifier.testTag("wallpaper_open_ai_button")
                        )
                    }
                }

                // 2. TV-Native Live Wallpaper Audio Toggle + D-Pad Stepper Slider (Zero focus trap!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallpaper_live_audio_controls"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WallpaperTvPillButton(
                        label = if (liveSoundEnabled) "Sound: ON" else "Sound: MUTED",
                        icon = if (liveSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        highlighted = liveSoundEnabled,
                        onClick = { onToggleLiveSound(!liveSoundEnabled) },
                        modifier = Modifier.testTag("wallpaper_sound_switch")
                    )

                    TvDpadSlider(
                        label = "Live Wallpaper Independent Volume",
                        valueText = if (liveSoundEnabled) "${(liveVolume * 100).roundToInt()}%" else "Muted",
                        value = liveVolume,
                        valueRange = 0f..1f,
                        step = 0.1f,
                        enabled = liveSoundEnabled,
                        accentColor = TvCyanPrimary,
                        onValueChange = onChangeLiveVolume,
                        modifier = Modifier.weight(1f),
                        testTagName = "wallpaper_volume_slider"
                    )
                }

                // 3. Horizontal 28-Theme Filter Bar (All 140 CleanYourTV Wallpapers organized cleanly!)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallpaper_theme_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(themeGroups, key = { it.themeId }) { group ->
                        val isActive = selectedThemeId == group.themeId
                        WallpaperThemeChip(
                            label = if (group.themeId == CleanYourTvWallpapers.THEME_ALL) {
                                group.label
                            } else {
                                "${group.label} (${group.count})"
                            },
                            selected = isActive,
                            onClick = { selectedThemeId = group.themeId },
                            modifier = Modifier.testTag("wallpaper_theme_${group.themeId}")
                        )
                    }
                }

                // 4. Fast Lazy-Loaded 16:9 Wallpaper Grid (All 140 real wallpapers + Live presets)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 190.dp),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("wallpaper_grid")
                ) {
                    items(filteredWallpapers, key = { it.id }) { preset ->
                        WallpaperCardItem(
                            preset = preset,
                            selected = preset.id == selectedWallpaperId,
                            onClick = { onSelectWallpaper(preset.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperTvPillButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe = false),
        label = "wp_pill_scale"
    )
    val bgColor = when {
        isFocused -> Color.White
        highlighted -> Color(0xFF1F2B44)
        else -> Color(0xFF171B26)
    }
    val fgColor = if (isFocused) Color.Black else Color.White

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(40.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = if (isFocused) 2.2.dp else 1.dp,
                color = if (isFocused) Color.White else if (highlighted) TvCyanPrimary else Color.White.copy(alpha = 0.30f),
                shape = CircleShape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fgColor, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isFocused || highlighted) FontWeight.Bold else FontWeight.Medium,
            color = fgColor,
            maxLines = 1
        )
    }
}

@Composable
private fun WallpaperThemeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val bgColor = when {
        isFocused -> Color.White
        selected -> TvCyanPrimary.copy(alpha = 0.25f)
        else -> Color(0xFF151924)
    }
    val fgColor = if (isFocused) Color.Black else Color.White

    Box(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = if (isFocused || selected) 1.8.dp else 1.dp,
                color = when {
                    isFocused -> Color.White
                    selected -> TvCyanPrimary
                    else -> Color.White.copy(alpha = 0.22f)
                },
                shape = CircleShape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isFocused || selected) FontWeight.Bold else FontWeight.Medium,
            color = fgColor,
            maxLines = 1
        )
    }
}

@Composable
private fun WallpaperCardItem(
    preset: WallpaperPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.045f else 1f,
        animationSpec = CleanYourTvMotion.focusScaleSpec(lowRamSafe = false),
        label = "wp_card_scale"
    )
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (isFocused) 2.8.dp else if (selected) 2.2.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusWhite
                    selected -> TvCyanPrimary
                    else -> Color(0x30FFFFFF)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .testTag("wallpaper_card_${preset.id}")
    ) {
        when {
            !preset.assetPath.isNullOrBlank() -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data("file:///android_asset/${preset.assetPath}")
                        .size(420, 236)
                        .crossfade(true)
                        .build(),
                    contentDescription = preset.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            preset.drawableRes != null -> {
                Image(
                    painter = painterResource(id = preset.drawableRes),
                    contentDescription = preset.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(preset.gradientStart),
                                    Color(preset.gradientMid),
                                    Color(preset.gradientEnd)
                                )
                            )
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC040914))
                    )
                )
        )

        if (preset.soundProfile != AmbientSoundProfile.NONE) {
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = TvEmeraldAccent.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = TvObsidian,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "LIVE SOUND",
                        style = MaterialTheme.typography.labelSmall,
                        color = TvObsidian
                    )
                }
            }
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected wallpaper",
                tint = TvCyanPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(20.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = preset.themeLabel.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TvCyanPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TvTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
