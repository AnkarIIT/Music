package com.example.music.ui.theme

import android.os.Build
import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * A custom Surface that provides a glassmorphic effect.
 * Uses RenderEffect.blur for API 31+ (Android 12+), falls back to semi-transparent background for older devices.
 */
@Composable
fun GlassmorphicSurface(
    modifier: Modifier = Modifier,
    blurRadius: Int = 20,
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val glassColor = if (isDark) DarkAppleMaterialStroke else LightAppleMaterialStroke
    val glassStroke = if (isDark) DarkAppleMaterialStroke.copy(alpha = 0.5f) else LightAppleMaterialStroke.copy(alpha = 0.5f)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    renderEffect = RenderEffect.createBlurEffect(
                        blurRadius.dp.toPx(),
                        blurRadius.dp.toPx(),
                        Shader.TileMode.CLAMP
                    ).asComposeRenderEffect()
                }
                .background(glassColor)
                .border(1.dp, glassStroke, RoundedCornerShape(16.dp))
        ) {
            content()
        }
    } else {
        // Fallback for older devices - no background blur, just semi-transparent
        Box(
            modifier = modifier
                .background(glassColor.copy(alpha = 0.3f))
                .border(1.dp, glassStroke, RoundedCornerShape(16.dp))
        ) {
            content()
        }
    }
}

/**
 * Glassmorphic Card - simpler card with glass background
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    elevation: androidx.compose.material3.CardElevation = androidx.compose.material3.CardDefaults.cardElevation(
        defaultElevation = 0.dp
    ),
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val glassColor = if (isDark) DarkAppleMaterialStroke else LightAppleMaterialStroke

    androidx.compose.material3.Card(
        modifier = modifier,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = glassColor
        ),
        elevation = elevation,
        shape = RoundedCornerShape(16.dp),
        content = content
    )
}

/**
 * Apple-style rounded corner shapes
 */
object AppleShapes {
    val Xs = RoundedCornerShape(3.dp)    // Tiny badges
    val Small = RoundedCornerShape(5.dp) // Mini player thumb, chips
    val Medium = RoundedCornerShape(7.dp) // Standard cards, buttons
    val Large = RoundedCornerShape(10.dp) // Medium cards
    val XLarge = RoundedCornerShape(14.dp) // Large cards
    val XXLarge = RoundedCornerShape(24.dp) // Now Playing artwork
    val Pill = RoundedCornerShape(9999.dp) // Full pill
}

// ============================================================
// Color Schemes (Apple Music) - using only stable Material3 ColorScheme parameters
// ============================================================

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryRed,                    // #F82C44 - brand red
    secondary = AppleBlue,                   // #0091FF - links, CTAs
    tertiary = AppleBlue,                    // Same as secondary
    background = DarkBackground,             // #262628
    surface = DarkSurface,                   // #1C1C1E
    surfaceVariant = DarkSurfaceVariant,     // #2C2C2E
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = DarkOnBackground,         // #FFFFFF
    onSurface = DarkOnSurface,               // #EBEBF5
    onSurfaceVariant = DarkSecondaryLabel,   // 60% white
    outline = DarkOutline,                   // #545458
    outlineVariant = DarkSeparator,          // #38383A
    primaryContainer = PrimaryRed.copy(alpha = 0.15f),
    secondaryContainer = AppleBlue.copy(alpha = 0.15f),
    tertiaryContainer = AppleBlue.copy(alpha = 0.15f),
    onPrimaryContainer = PrimaryRed,
    onSecondaryContainer = AppleBlue,
    onTertiaryContainer = AppleBlue,
    error = PrimaryRedLight,
    onError = Color.White,
    errorContainer = PrimaryRedLight.copy(alpha = 0.15f),
    onErrorContainer = PrimaryRedLight,
    scrim = Color.Black,
    shadow = Color.Black,
    inverseSurface = LightSurface,
    inverseOnSurface = LightOnSurface,
    inversePrimary = PrimaryRed
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRedLight,               // #FF3B30
    secondary = AppleBlueLight,              // #0088FF
    tertiary = AppleBlueLight,
    background = LightBackground,            // #F5F5F7
    surface = LightSurface,                  // #FFFFFF
    surfaceVariant = LightSurfaceVariant,    // #EFEFF4
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = LightOnBackground,        // #000000
    onSurface = LightOnSurface,              // #3C3C43
    onSurfaceVariant = LightSecondaryLabel,  // 60% black
    outline = LightOutline,                  // #79747E
    outlineVariant = LightSeparator,         // #EFEFEF
    primaryContainer = PrimaryRedLight.copy(alpha = 0.15f),
    secondaryContainer = AppleBlueLight.copy(alpha = 0.15f),
    tertiaryContainer = AppleBlueLight.copy(alpha = 0.15f),
    onPrimaryContainer = PrimaryRedLight,
    onSecondaryContainer = AppleBlueLight,
    onTertiaryContainer = AppleBlueLight,
    error = PrimaryRedLight,
    onError = Color.White,
    errorContainer = PrimaryRedLight.copy(alpha = 0.15f),
    onErrorContainer = PrimaryRedLight,
    scrim = Color.Black,
    shadow = Color.Black,
    inverseSurface = DarkSurface,
    inverseOnSurface = DarkOnSurface,
    inversePrimary = PrimaryRedLight
)

// ============================================================
// Inter Font Family (SF Pro substitute)
// ============================================================

private val InterFontFamily = FontFamily.Default