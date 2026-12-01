package io.github.aedev.flow.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/** Shared backdrop source state for frosted glass chrome layers (top bar, bottom nav, mini players). */
val LocalFrostHazeState = staticCompositionLocalOf<HazeState?> { null }

/** Whether the trending Glassy Frost visual treatment is active for the current theme. */
val LocalFrostGlassEnabled = compositionLocalOf { false }

/** Set by [FlowScrollAwayLayout] so a nested [FlowTopBar] avoids double-blurring inside the header. */
val LocalInsideFrostHeader = compositionLocalOf { false }

object FrostGlassDefaults {
    val BlurRadius: Dp = 22.dp
    const val NOISE_FACTOR: Float = 0.055f
    val CardCornerRadius: Dp = 20.dp
    val ChipCornerRadius: Dp = 14.dp
    val BorderWidth: Dp = 1.dp

    val DarkBackdropAuroraA = Color(0xFF0E3A5E)
    val DarkBackdropAuroraB = Color(0xFF1B2452)
    val DarkBackdropAuroraC = Color(0xFF0B4F6C)

    val LightBackdropAuroraA = Color(0xFFC5E5FF)
    val LightBackdropAuroraB = Color(0xFFD9DAFF)
    val LightBackdropAuroraC = Color(0xFFD2F3FA)

    val SpecularHighlightLight = Color(0xFFFFFFFF)
    val SpecularShadowDark = Color(0xFF0B1526)
}

/**
 * Static atmospheric aurora wash rendered behind the root scaffold when Glassy Frost is active.
 * Kept intentionally static (no frame-clock animations) so it adds zero GPU/battery overhead at rest.
 */
fun Modifier.frostAmbientBackdrop(
    enabled: Boolean,
    baseBackground: Color,
): Modifier {
    if (!enabled) return background(baseBackground)
    val isDark = baseBackground.luminance() < 0.5f
    return drawBehind {
        drawRect(baseBackground)
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@drawBehind

        val primaryPool =
            if (isDark) FrostGlassDefaults.DarkBackdropAuroraA.copy(alpha = 0.55f)
            else FrostGlassDefaults.LightBackdropAuroraA.copy(alpha = 0.72f)
        val secondaryPool =
            if (isDark) FrostGlassDefaults.DarkBackdropAuroraB.copy(alpha = 0.45f)
            else FrostGlassDefaults.LightBackdropAuroraB.copy(alpha = 0.60f)
        val accentPool =
            if (isDark) FrostGlassDefaults.DarkBackdropAuroraC.copy(alpha = 0.35f)
            else FrostGlassDefaults.LightBackdropAuroraC.copy(alpha = 0.50f)

        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(primaryPool, Color.Transparent),
                    center = Offset(w * 0.16f, h * 0.12f),
                    radius = w * 0.95f,
                ),
        )
        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(secondaryPool, Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.42f),
                    radius = w * 0.85f,
                ),
        )
        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(accentPool, Color.Transparent),
                    center = Offset(w * 0.35f, h * 0.88f),
                    radius = w * 0.90f,
                ),
        )
    }
}

@Composable
fun frostRimBrush(isDark: Boolean, strong: Boolean = false): Brush {
    val topAlpha =
        when {
            strong && isDark -> 0.42f
            strong -> 0.88f
            isDark -> 0.24f
            else -> 0.72f
        }
    val midAlpha = if (isDark) 0.10f else 0.32f
    val bottomAlpha = if (isDark) 0.05f else 0.14f
    return Brush.linearGradient(
        colors =
            listOf(
                FrostGlassDefaults.SpecularHighlightLight.copy(alpha = topAlpha),
                MaterialTheme.colorScheme.primary.copy(alpha = midAlpha),
                if (isDark) {
                    FrostGlassDefaults.SpecularHighlightLight.copy(alpha = bottomAlpha)
                } else {
                    FrostGlassDefaults.SpecularShadowDark.copy(alpha = bottomAlpha)
                },
            ),
    )
}

@Composable
fun frostGlassBorder(strong: Boolean = false): BorderStroke {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return BorderStroke(FrostGlassDefaults.BorderWidth, frostRimBrush(isDark = isDark, strong = strong))
}

/**
 * Real-time frosted glass panel backed by Haze 2 [hazeBlur] and a diagonal specular rim.
 * Falls back cleanly to a translucent frost surface when no [HazeState] is attached.
 */
fun Modifier.frostGlassPanel(
    shape: Shape,
    blurRadius: Dp = FrostGlassDefaults.BlurRadius,
    surfaceAlpha: Float = 0.56f,
    strongBorder: Boolean = true,
): Modifier =
    composed {
        val enabled = LocalFrostGlassEnabled.current
        if (!enabled) return@composed this

        val hazeState = LocalFrostHazeState.current
        val scheme = MaterialTheme.colorScheme
        val isDark = scheme.background.luminance() < 0.5f
        val tintColor =
            if (isDark) {
                scheme.surfaceContainerHigh.copy(alpha = surfaceAlpha)
            } else {
                scheme.surface.copy(alpha = (surfaceAlpha + 0.16f).coerceAtMost(0.86f))
            }
        val rimBrush = frostRimBrush(isDark = isDark, strong = strongBorder)
        val clipped = clip(shape)
        val blurred =
            if (hazeState != null) {
                clipped.hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style =
                        HazeBlurStyle {
                            blurEnabled(true)
                            blurRadius(blurRadius)
                            noiseFactor(FrostGlassDefaults.NOISE_FACTOR)
                            backgroundColor(tintColor)
                        },
                    performanceMode = HazePerformanceMode.Balanced,
                )
            } else {
                clipped.background(tintColor)
            }
        blurred.border(FrostGlassDefaults.BorderWidth, rimBrush, shape)
    }

/**
 * Liquid-glass pill modifier using Haze 2 [hazeGlass] for floating navigation bars and pills.
 */
fun Modifier.frostGlassPill(
    shape: RoundedCornerShape,
    surfaceAlpha: Float = 0.42f,
): Modifier =
    composed {
        val enabled = LocalFrostGlassEnabled.current
        if (!enabled) return@composed this

        val hazeState = LocalFrostHazeState.current
        val scheme = MaterialTheme.colorScheme
        val isDark = scheme.background.luminance() < 0.5f
        val tintColor =
            if (isDark) {
                scheme.surfaceContainerHigh.copy(alpha = surfaceAlpha)
            } else {
                scheme.surface.copy(alpha = (surfaceAlpha + 0.22f).coerceAtMost(0.84f))
            }
        val rimBrush = frostRimBrush(isDark = isDark, strong = true)
        val clipped = clip(shape)
        val glassModifier =
            if (hazeState != null) {
                val style =
                    GlassStyle.regular.then {
                        shape(shape)
                        backgroundColor(tintColor)
                        tint(scheme.primary.copy(alpha = if (isDark) 0.14f else 0.08f))
                        specularIntensity(if (isDark) 0.90f else 0.70f)
                        ambientResponse(0.65f)
                        edgeSoftness(1.dp)
                    }
                clipped.hazeGlass(
                    input = HazeInput.Sources(hazeState),
                    style = style,
                    performanceMode = HazePerformanceMode.Balanced,
                )
            } else {
                clipped.background(tintColor)
            }
        glassModifier.border(FrostGlassDefaults.BorderWidth, rimBrush, shape)
    }

/**
 * Scroll-safe frosted glass card for video cards and shelf items inside lazy grids/lists.
 * Uses translucent tinting + specular edge highlight without per-item offscreen blur passes,
 * keeping 60-120 fps scrolling smooth.
 */
fun Modifier.frostGlassCard(
    shape: Shape = RoundedCornerShape(FrostGlassDefaults.CardCornerRadius),
    alpha: Float = 0.58f,
): Modifier =
    composed {
        val enabled = LocalFrostGlassEnabled.current
        if (!enabled) return@composed this

        val scheme = MaterialTheme.colorScheme
        val isDark = scheme.background.luminance() < 0.5f
        val cardFill =
            if (isDark) {
                scheme.surfaceContainer.copy(alpha = alpha)
            } else {
                scheme.surfaceContainerLowest.copy(alpha = (alpha + 0.18f).coerceAtMost(0.88f))
            }
        val rimBrush = frostRimBrush(isDark = isDark, strong = false)
        this
            .clip(shape)
            .background(cardFill, shape)
            .border(FrostGlassDefaults.BorderWidth, rimBrush, shape)
    }
