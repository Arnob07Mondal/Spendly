package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.DarkBgPrimary
import com.example.ui.theme.DarkBgSecondary
import com.example.ui.theme.PrimaryBlue
import kotlin.math.cos
import kotlin.math.sin

private val SoftMagenta = Color(0xFFC084FC)

@Composable
fun AtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_background_transition")

    // Blob 1: Electric Blue (28s loop)
    val blob1Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob1_angle"
    )

    // Blob 2: Deep Violet (34s loop)
    val blob2Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(34000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob2_angle"
    )

    // Blob 3: Cyan Accent (23s loop)
    val blob3Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(23000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob3_angle"
    )

    // Blob 4: Soft Magenta (41s loop)
    val blob4Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(41000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob4_angle"
    )

    // Hero Card Ambient Glow Pulse (12s breathing)
    val heroGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_glow_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DarkBgPrimary,
                        DarkBgSecondary,
                        DarkBgPrimary
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val maxDim = width.coerceAtLeast(height)

            // 1. Hero Card Breathing Ambient Glow behind upper area
            val heroGlowRadius = width * 0.65f
            val heroCenter = Offset(width * 0.5f, height * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = heroGlowAlpha),
                        AccentPurple.copy(alpha = heroGlowAlpha * 0.5f),
                        Color.Transparent
                    ),
                    center = heroCenter,
                    radius = heroGlowRadius
                ),
                center = heroCenter,
                radius = heroGlowRadius
            )

            // 2. Blob 1: Electric Blue (Top-Left organic wander)
            val b1X = width * 0.3f + (sin(blob1Progress.toDouble()) * width * 0.22f).toFloat()
            val b1Y = height * 0.25f + (cos(blob1Progress.toDouble() * 0.7) * height * 0.15f).toFloat()
            val b1Radius = maxDim * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.20f),
                        PrimaryBlue.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(b1X, b1Y),
                    radius = b1Radius
                ),
                center = Offset(b1X, b1Y),
                radius = b1Radius
            )

            // 3. Blob 2: Deep Violet (Top-Right to Center-Right)
            val b2X = width * 0.75f + (cos(blob2Progress.toDouble()) * width * 0.18f).toFloat()
            val b2Y = height * 0.35f + (sin(blob2Progress.toDouble() * 0.8) * height * 0.18f).toFloat()
            val b2Radius = maxDim * 0.52f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AccentPurple.copy(alpha = 0.18f),
                        AccentPurple.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(b2X, b2Y),
                    radius = b2Radius
                ),
                center = Offset(b2X, b2Y),
                radius = b2Radius
            )

            // 4. Blob 3: Cyan Accent (Bottom-Right to Bottom-Center)
            val b3X = width * 0.55f + (sin(blob3Progress.toDouble() * 0.9) * width * 0.25f).toFloat()
            val b3Y = height * 0.72f + (cos(blob3Progress.toDouble()) * height * 0.12f).toFloat()
            val b3Radius = maxDim * 0.42f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AccentCyan.copy(alpha = 0.16f),
                        AccentCyan.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(b3X, b3Y),
                    radius = b3Radius
                ),
                center = Offset(b3X, b3Y),
                radius = b3Radius
            )

            // 5. Blob 4: Soft Magenta (Lower Left / Mid-layer depth)
            val b4X = width * 0.22f + (cos(blob4Progress.toDouble() * 0.6) * width * 0.2f).toFloat()
            val b4Y = height * 0.60f + (sin(blob4Progress.toDouble()) * height * 0.16f).toFloat()
            val b4Radius = maxDim * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SoftMagenta.copy(alpha = 0.12f),
                        SoftMagenta.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    center = Offset(b4X, b4Y),
                    radius = b4Radius
                ),
                center = Offset(b4X, b4Y),
                radius = b4Radius
            )
        }

        content()
    }
}

