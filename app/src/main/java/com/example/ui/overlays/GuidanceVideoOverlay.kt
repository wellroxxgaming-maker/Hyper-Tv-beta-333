package com.example.ui.overlays

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.CreatorLinks
import com.example.ui.components.TvActionChip
import kotlinx.coroutines.delay

private data class GuidanceSlide(
    val title: String,
    val detail: String,
    val tip: String
)

private val offlineGuidanceSlides = listOf(
    GuidanceSlide(
        title = "1. Hyper Tv launcher + CleanYourTV 3.6.0 Engine",
        detail = "Dual-Spec Smooth Home Screen: Full High-End Party Mode & AI HUD, or switch to Low-End CleanYourTV Safe Mode for ultra-smooth 60fps on 1-2 GB RAM TV boxes.",
        tip = "Use D-pad Left/Right on any Settings or Wallpaper slider for instant smooth adjustments."
    ),
    GuidanceSlide(
        title = "2. 140 Real CleanYourTV Wallpapers & 4K Live Video",
        detail = "Browse all 140 offline wallpapers organized across 28 themes, or pick any 4K Live Video wallpaper with independent volume control.",
        tip = "Open Settings → Wallpapers to filter by theme or set Pure Obsidian."
    ),
    GuidanceSlide(
        title = "3. Inbuilt Google Gemini AI & Audible Blind Voice Engine",
        detail = "Ask Google Gemini in Malayalam, Hindi, or English. Single-Click Blind Voice Readout speaks every focused icon and slider clearly over TV speakers.",
        tip = "Press 00 on your TV remote for Gemini, or 0 to hear Time & Climate aloud."
    ),
    GuidanceSlide(
        title = "4. Party Mode Icon Lighting, SmartTube Cinema & Mobile Remote",
        detail = "Party Mode lights up TV edges, Home dock icons, and top pills together! Connect Hyper TV Remote on your phone over Wi-Fi or Bluetooth.",
        tip = "Subscribe to Trucker of Well ROXX for permanent new Video & Shorts alerts!"
    )
)

/**
 * Inbuilt Offline Native Guideline Video Player for Hyper Tv launcher.
 * Plays the bundled `res/raw/hyper_tv_guideline.mp4` (`Hyper zip.mp4`) immediately offline
 * using hardware-accelerated Android VideoView with full TV D-pad OSD controls.
 */
@Composable
fun GuidanceVideoOverlay(
    isOnline: Boolean,
    videoId: String = CreatorLinks.GUIDANCE_VIDEO_ID,
    playerTitle: String = "Hyper Tv launcher • Official Guideline Video",
    onOpenExternalVideo: () -> Unit,
    onOpenCreatorChannel: () -> Unit,
    onSpeakSlide: (String) -> Unit,
    onFinish: () -> Unit
) {
    BackHandler(onBack = onFinish)

    val context = LocalContext.current
    var showSlides by rememberSaveable { mutableStateOf(false) }
    var playbackFailed by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var slideIndex by rememberSaveable { mutableIntStateOf(0) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    val continueFocus = remember { FocusRequester() }

    val rawVideoUri = remember(context.packageName) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.hyper_tv_guideline}")
    }

    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { continueFocus.requestFocus() }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            videoViewRef = null
            mediaPlayerRef = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusGroup()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("smarttube_guidance_player")
    ) {
        // 1. Hardware-Accelerated Offline Bundled Guideline Video Player
        if (!showSlides && !playbackFailed) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        videoViewRef = this
                        setVideoURI(rawVideoUri)
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = false
                            mp.setVolume(1.0f, 1.0f)
                            start()
                            isPlaying = true
                        }
                        setOnCompletionListener {
                            isPlaying = false
                        }
                        setOnErrorListener { _, _, _ ->
                            playbackFailed = true
                            true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )
        } else {
            val slide = offlineGuidanceSlides[slideIndex]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070A12))
                    .padding(horizontal = 48.dp, vertical = 88.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF111624),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth(0.86f)
                ) {
                    Column(
                        modifier = Modifier.padding(26.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "HYPER TV LAUNCHER GUIDE (${slideIndex + 1}/${offlineGuidanceSlides.size})",
                            color = Color(0xFF56CCF2),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = slide.title,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = slide.detail,
                            color = Color(0xFFE2E8F0),
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )
                        Text(
                            text = "Tip: ${slide.tip}",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TvActionChip(
                                label = "Previous",
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                onClick = {
                                    slideIndex = if (slideIndex > 0) slideIndex - 1 else offlineGuidanceSlides.lastIndex
                                }
                            )
                            TvActionChip(
                                label = "Read Aloud",
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                onClick = { onSpeakSlide("${slide.title}. ${slide.detail}") }
                            )
                            TvActionChip(
                                label = "Next Slide",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = {
                                    slideIndex = (slideIndex + 1) % offlineGuidanceSlides.size
                                }
                            )
                        }
                    }
                }
            }
        }

        // 2. Top OSD Brand Bar with Liquid-Glass Hyper Tv launcher Logo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xE0000000), Color.Transparent)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hyper_tv_logo_square),
                    contentDescription = "Hyper Tv launcher Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column {
                    Text(
                        text = playerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "OFFLINE BUNDLED GUIDE • ${CreatorLinks.BUILDER_NAME}",
                        color = Color(0xFF56CCF2),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            TvActionChip(
                label = "Subscribe @truckerofwellroxx",
                icon = Icons.Rounded.Subscriptions,
                onClick = onOpenCreatorChannel,
                testTag = "guidance_subscribe_channel"
            )
        }

        // 3. Bottom TV Remote OSD Control Deck
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xEE000000))
                    )
                )
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!showSlides && !playbackFailed) {
                    TvActionChip(
                        label = if (isPlaying) "Pause" else "Play",
                        icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        onClick = {
                            val vv = videoViewRef
                            if (vv != null) {
                                if (vv.isPlaying) {
                                    vv.pause()
                                    isPlaying = false
                                } else {
                                    vv.start()
                                    isPlaying = true
                                }
                            }
                        },
                        testTag = "smarttube_play_pause"
                    )
                    TvActionChip(
                        label = "-10s",
                        icon = Icons.Rounded.Replay10,
                        onClick = {
                            videoViewRef?.let { vv ->
                                vv.seekTo((vv.currentPosition - 10_000).coerceAtLeast(0))
                            }
                        },
                        testTag = "smarttube_rewind"
                    )
                    TvActionChip(
                        label = "+10s",
                        icon = Icons.Rounded.Forward10,
                        onClick = {
                            videoViewRef?.let { vv ->
                                vv.seekTo((vv.currentPosition + 10_000).coerceAtMost(vv.duration.coerceAtLeast(0)))
                            }
                        },
                        testTag = "smarttube_forward"
                    )
                    TvActionChip(
                        label = "Replay",
                        icon = Icons.Rounded.Refresh,
                        onClick = {
                            videoViewRef?.let { vv ->
                                vv.seekTo(0)
                                vv.start()
                                isPlaying = true
                            }
                        },
                        testTag = "smarttube_reload"
                    )
                }
                TvActionChip(
                    label = if (showSlides) "Play Video" else "Guide Slides",
                    icon = Icons.Rounded.Slideshow,
                    onClick = {
                        showSlides = !showSlides
                        playbackFailed = false
                    },
                    testTag = "guidance_toggle_slides"
                )
                if (isOnline) {
                    TvActionChip(
                        label = "YouTube",
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        onClick = onOpenExternalVideo,
                        testTag = "guidance_open_external"
                    )
                }
            }

            TvActionChip(
                label = "Let's Go — Continue",
                icon = Icons.Rounded.CheckCircle,
                selected = true,
                onClick = onFinish,
                modifier = Modifier.focusRequester(continueFocus),
                testTag = "guidance_lets_go_continue"
            )
        }
    }
}
