package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ProShiftLogo
import com.example.ui.components.ProShiftLogoVariant
import com.example.ui.components.proShiftLogoColors
import com.example.ui.i18n.LocalIsEnglish
import com.example.ui.theme.ProshiftMonoFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 60fps Opal-inspired Fluid Logo Reveal Splash Screen.
 * Features a spring-over-driven logo scale reveal, ambient radial aura glow,
 * and staggered micro-slide tagline animation.
 */
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    holdDurationMillis: Long = 750L
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val logoColors = remember(isDark) { proShiftLogoColors(isDark) }
    val accentBrush = remember(logoColors) {
        Brush.horizontalGradient(listOf(logoColors.nightShift, logoColors.dayShift))
    }
    val isEnglish = LocalIsEnglish.current

    // Phase 1: Logo Scale & Alpha Spring
    val logoScale = remember { Animatable(0.70f) }
    val logoAlpha = remember { Animatable(0f) }

    // Phase 2: Tagline & Sheen Staggered Slide Up
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(28f) }

    // Phase 3: Ambient Radial Glow Aura
    val glowAura = remember { Animatable(0.15f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            glowAura.animateTo(
                targetValue = 0.85f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessVeryLow
                )
            )
        }

        delay(180)

        launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            )
        }
        launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        delay(holdDurationMillis)
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("splash_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Radial Opal Glow Aura
        Box(
            modifier = Modifier
                .size(240.dp)
                .graphicsLayer {
                    alpha = glowAura.value
                    scaleX = logoScale.value * 1.15f
                    scaleY = logoScale.value * 1.15f
                }
                .blur(36.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            logoColors.dayShift.copy(alpha = 0.35f),
                            logoColors.nightShift.copy(alpha = 0.20f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Spring Reveal Logo
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = logoAlpha.value
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                },
                contentAlignment = Alignment.Center
            ) {
                ProShiftLogo(
                    variant = ProShiftLogoVariant.STACKED,
                    withRing = true,
                    height = 148.dp,
                    colors = logoColors,
                    contentDescription = stringResource(id = R.string.splash_logo_content_description),
                    modifier = Modifier.testTag("splash_app_logo")
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Staggered Slide-Up Tagline & Version Sheen
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(3.dp)
                        .background(
                            brush = accentBrush,
                            shape = RoundedCornerShape(2.dp)
                        )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(
                        id = if (isEnglish) R.string.splash_tagline_en else R.string.splash_tagline_tr
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.testTag("splash_app_tagline")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .background(colorScheme.surfaceContainerHigh, RoundedCornerShape(6.dp))
                        .border(1.dp, logoColors.dayShift.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "v2.1.2 • TITANIUM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = ProshiftMonoFont,
                        color = logoColors.dayShift,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
