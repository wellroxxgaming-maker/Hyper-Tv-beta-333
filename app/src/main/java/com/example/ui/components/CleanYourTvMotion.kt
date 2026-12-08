package com.example.ui.components

import android.content.ComponentCallbacks2
import android.view.KeyEvent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EdgeLightingStyle
import com.example.data.EdgeSignalMode
import kotlin.math.roundToInt

/**
 * CleanYourTV 3.6.0 Motion Physics, GlassView Focus Sheen, MemoryTrimPolicy & Party Rim Glow.
 * Shared across BOTH Low-End Safe Mode (critically damped 90ms zero-bounce glide)
 * and High-End Performance Mode (silky spring glide + glass top-45% specular sheen).
 */
object CleanYourTvMotion {
    const val REDUCED_MS = 90
    const val APP_OPEN_MS = 200
    const val TILE_ENTER_MS = 420
    const val HIGH_END_FOCUS_SCALE = 1.075f
    const val LOW_END_FOCUS_SCALE = 1.045f

    /** Matches @android:interpolator/decelerate_cubic used in CleanYourTV 3.6.0 */
    val DecelerateCubic = CubicBezierEasing(0.0f, 0.0f, 0.25f, 1.0f)

    fun focusScaleSpec(lowRamSafe: Boolean) = if (lowRamSafe) {
        tween<Float>(durationMillis = REDUCED_MS, easing = DecelerateCubic)
    } else {
        spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 460f
        )
    }

    /** Exact CleanYourTV 3.6.0 MemoryTrimPolicy: only release off-screen caches when Home is not started. */
    fun shouldReleaseOffscreenCaches(level: Int, homeStarted: Boolean): Boolean {
        if (homeStarted) return false
        return level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
    }
}

/**
 * Synchronized Party Mode / Edge Signal animated glow phase shared by the TV outer edge,
 * Home Dock app icons, and top HUD/Mode pills so everything pulses harmoniously together.
 */
data class PartyGlowFrame(
    val active: Boolean,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val alpha: Float
)

@Composable
fun rememberPartyGlowFrame(
    partyModeEnabled: Boolean,
    signalMode: EdgeSignalMode,
    style: EdgeLightingStyle,
    focusedAccentColor: Color,
    customRainbowHue: Float,
    lowRamSafe: Boolean,
    beatLevel: Float = 0f
): PartyGlowFrame {
    val active = partyModeEnabled || signalMode != EdgeSignalMode.NONE
    if (!active) {
        return PartyGlowFrame(
            active = false,
            primary = Color.White,
            secondary = Color.White,
            tertiary = Color.White,
            alpha = 0f
        )
    }

    val transition = rememberInfiniteTransition(label = "party_sync_glow")
    val hueDuration = when {
        signalMode == EdgeSignalMode.POLICE_RED_BLUE -> 520
        signalMode == EdgeSignalMode.CINEMA_ACTION_IMPACT -> 1400
        signalMode == EdgeSignalMode.ROMANCE_SLOW_MOTION -> 7200
        signalMode == EdgeSignalMode.SAD_BASS_DEEP -> 6400
        signalMode == EdgeSignalMode.MUSIC_RGB -> 2400
        lowRamSafe -> 9000
        else -> 4800
    }
    val hue by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = hueDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "party_sync_hue"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (signalMode == EdgeSignalMode.POLICE_RED_BLUE) 260 else 1600,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "party_sync_pulse"
    )

    val beatBoost = beatLevel.coerceIn(0f, 1f)
    val policePhase = hue < 180f

    val c1: Color
    val c2: Color
    val c3: Color
    when (signalMode) {
        EdgeSignalMode.POLICE_RED_BLUE -> {
            c1 = if (policePhase) Color(0xFFFF1744) else Color(0xFF2979FF)
            c2 = if (policePhase) Color(0xFF2979FF) else Color(0xFFFF1744)
            c3 = c1
        }
        EdgeSignalMode.MUSIC_RGB -> {
            c1 = Color.hsv(hue, 0.96f, 1f)
            c2 = Color.hsv((hue + 120f) % 360f, 0.96f, 1f)
            c3 = Color.hsv((hue + 240f) % 360f, 0.96f, 1f)
        }
        EdgeSignalMode.ROMANCE_SLOW_MOTION -> {
            c1 = Color(0xFFF43F5E)
            c2 = Color(0xFFA855F7)
            c3 = Color(0xFFFB7185)
        }
        EdgeSignalMode.CINEMA_ACTION_IMPACT -> {
            c1 = Color(0xFFFF6D00)
            c2 = Color(0xFFFFD600)
            c3 = Color(0xFFFF1744)
        }
        EdgeSignalMode.SAD_BASS_DEEP -> {
            c1 = Color(0xFF1D4ED8)
            c2 = Color(0xFF312E81)
            c3 = Color(0xFF0EA5E9)
        }
        EdgeSignalMode.NONE -> {
            c1 = when (style) {
                EdgeLightingStyle.DYNAMIC_FOCUS -> focusedAccentColor
                EdgeLightingStyle.CYBER_CYAN -> Color(0xFF00F5B8)
                EdgeLightingStyle.RAINBOW_CUSTOM -> Color.hsv(customRainbowHue.coerceIn(0f, 360f), 0.92f, 1f)
                else -> Color.hsv(hue, 0.92f, 1f)
            }
            c2 = when (style) {
                EdgeLightingStyle.CYBER_CYAN -> Color(0xFF56CCF2)
                EdgeLightingStyle.RAINBOW_CUSTOM -> Color.hsv((customRainbowHue + 55f) % 360f, 0.90f, 1f)
                else -> Color.hsv((hue + 120f) % 360f, 0.92f, 1f)
            }
            c3 = when (style) {
                EdgeLightingStyle.CYBER_CYAN -> Color(0xFF3B82F6)
                EdgeLightingStyle.RAINBOW_CUSTOM -> Color.hsv((customRainbowHue + 300f) % 360f, 0.90f, 1f)
                else -> Color.hsv((hue + 240f) % 360f, 0.92f, 1f)
            }
        }
    }

    return PartyGlowFrame(
        active = true,
        primary = c1,
        secondary = c2,
        tertiary = c3,
        alpha = (pulse * 0.85f + beatBoost * 0.15f).coerceIn(0.45f, 1.0f)
    )
}

/**
 * Draws CleanYourTV 3.6.0's GlassView specular highlight + synchronized Party Mode glowing border
 * around any app icon or HUD pill without extra view hierarchy nesting.
 */
fun Modifier.cleanYourTvGlassOverlay(
    isFocused: Boolean,
    cornerRadius: Dp,
    partyGlow: PartyGlowFrame,
    phaseIndex: Int = 0,
    lowRamSafe: Boolean = false
): Modifier = this.drawWithContent {
    drawContent()
    val rPx = cornerRadius.toPx()

    // 1. CleanYourTV GlassView top-45% specular sheen on focused tiles/pills
    if (isFocused && !lowRamSafe) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.48f
            ),
            cornerRadius = CornerRadius(rPx, rPx)
        )
    }

    // 2. Party Mode / Signal Mode animated colorful luminous rim wrapping icons & top pills
    if (partyGlow.active) {
        val shifted = when (phaseIndex % 3) {
            0 -> listOf(partyGlow.primary, partyGlow.secondary, partyGlow.tertiary, partyGlow.primary)
            1 -> listOf(partyGlow.secondary, partyGlow.tertiary, partyGlow.primary, partyGlow.secondary)
            else -> listOf(partyGlow.tertiary, partyGlow.primary, partyGlow.secondary, partyGlow.tertiary)
        }
        val strokeW = (if (isFocused) 3.2.dp else 2.2.dp).toPx()
        // Soft outer halo stroke
        drawRoundRect(
            brush = Brush.sweepGradient(
                colors = shifted.map { it.copy(alpha = partyGlow.alpha * 0.42f) },
                center = Offset(size.width / 2f, size.height / 2f)
            ),
            topLeft = Offset(strokeW / 2f, strokeW / 2f),
            size = Size(size.width - strokeW, size.height - strokeW),
            cornerRadius = CornerRadius(rPx, rPx),
            style = Stroke(width = strokeW * 2.2f)
        )
        // Crisp luminous rim
        drawRoundRect(
            brush = Brush.sweepGradient(
                colors = shifted.map { it.copy(alpha = partyGlow.alpha) },
                center = Offset(size.width / 2f, size.height / 2f)
            ),
            topLeft = Offset(strokeW / 2f, strokeW / 2f),
            size = Size(size.width - strokeW, size.height - strokeW),
            cornerRadius = CornerRadius(rPx, rPx),
            style = Stroke(width = strokeW)
        )
    }
}

/**
 * TV-Native D-Pad Stepper Slider:
 * - Single focus node (zero focus traps!)
 * - D-Pad LEFT / RIGHT adjusts value smoothly in steps with live visual feedback
 * - D-Pad UP / DOWN traverses seamlessly to neighboring settings rows
 * - Also supports touch/OK quick-stepping on phones/tablets
 */
@Composable
fun TvDpadSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    rainbowTrack: Boolean = false,
    accentColor: Color = Color(0xFF56CCF2),
    onFocused: (() -> Unit)? = null,
    testTagName: String = "tv_dpad_slider"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val minVal = valueRange.start
    val maxVal = valueRange.endInclusive
    val fraction = ((value - minVal) / (maxVal - minVal).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            !enabled -> Color(0xFF111111)
            isFocused -> Color(0xFF1E293B)
            else -> Color(0xFF161616)
        },
        border = BorderStroke(
            width = if (isFocused) 2.5.dp else 1.dp,
            color = when {
                !enabled -> Color.White.copy(alpha = 0.12f)
                isFocused -> Color.White
                else -> Color.White.copy(alpha = 0.24f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .onPreviewKeyEvent { keyEvent ->
                if (!enabled || keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (keyEvent.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        val next = (value - step).coerceIn(minVal, maxVal)
                        onValueChange(next)
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        val next = (value + step).coerceIn(minVal, maxVal)
                        onValueChange(next)
                        true
                    }
                    else -> false
                }
            }
            .onFocusChanged { if (it.isFocused) onFocused?.invoke() }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) {
                // OK/Click cycles forward by step and wraps to min when at max (convenient for 1-button remotes/touch)
                val next = if (value + step > maxVal + (step * 0.1f)) minVal else (value + step).coerceIn(minVal, maxVal)
                onValueChange(next)
            }
            .testTag(testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) Color.White else Color(0xFF777777),
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isFocused && enabled) {
                        Text(
                            text = "◀ D-PAD ▶",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (isFocused && enabled) Color.White else Color(0xFF262626)
                    ) {
                        Text(
                            text = valueText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFocused && enabled) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Decrease $label",
                    tint = if (isFocused && enabled) Color.White else Color(0xFF888888),
                    modifier = Modifier.size(20.dp)
                )

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(CircleShape)
                ) {
                    val trackH = 8.dp.toPx()
                    val centerY = size.height / 2f
                    val topY = centerY - trackH / 2f
                    val radius = trackH / 2f

                    if (rainbowTrack) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.hsv(0f, 0.95f, 1f),
                                    Color.hsv(60f, 0.95f, 1f),
                                    Color.hsv(120f, 0.95f, 1f),
                                    Color.hsv(180f, 0.95f, 1f),
                                    Color.hsv(240f, 0.95f, 1f),
                                    Color.hsv(300f, 0.95f, 1f),
                                    Color.hsv(360f, 0.95f, 1f)
                                )
                            ),
                            topLeft = Offset(0f, topY),
                            size = Size(size.width, trackH),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    } else {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(0f, topY),
                            size = Size(size.width, trackH),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                        val fillW = (size.width * fraction).coerceAtLeast(trackH)
                        drawRoundRect(
                            color = if (enabled) {
                                if (isFocused) Color.White else accentColor
                            } else {
                                Color(0xFF555555)
                            },
                            topLeft = Offset(0f, topY),
                            size = Size(fillW, trackH),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }

                    val thumbR = if (isFocused) 7.5.dp.toPx() else 6.dp.toPx()
                    val thumbX = (size.width * fraction).coerceIn(thumbR, size.width - thumbR)
                    drawCircle(
                        color = if (enabled) Color.White else Color(0xFF777777),
                        radius = thumbR,
                        center = Offset(thumbX, centerY)
                    )
                    if (isFocused && enabled) {
                        drawCircle(
                            color = accentColor,
                            radius = thumbR * 0.45f,
                            center = Offset(thumbX, centerY)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Increase $label",
                    tint = if (isFocused && enabled) Color.White else Color(0xFF888888),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
