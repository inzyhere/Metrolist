/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.utils.isAndroidTv
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.FocusOutlineProvider
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider
import com.metrolist.shared.ui.theme.DefaultThemeColor
import com.metrolist.shared.ui.theme.LocalCompactAndroidVisuals
import com.metrolist.shared.ui.theme.LocalPlayerDarkThemeColorScheme
import com.metrolist.shared.ui.theme.MetrolistShapes
import com.metrolist.shared.ui.theme.ThemeColorExtractor
import com.metrolist.shared.ui.theme.animateColorScheme
import com.metrolist.shared.ui.theme.morphSafe
import com.metrolist.shared.ui.theme.orIfIllegible
import com.metrolist.shared.ui.theme.pureBlack
import com.metrolist.shared.ui.theme.rememberDynamicColorScheme
import com.metrolist.shared.ui.theme.shouldUseSystemDynamicColors
import com.metrolist.shared.ui.theme.themeColorScheme
import timber.log.Timber

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    themeColorFromArtwork: Boolean = false,
    dynamicColor: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    SystemBarIconContrast(darkTheme)
    val isTv = remember(context) { context.isAndroidTv() }

    val defaultAccent = !dynamicColor && !themeColorFromArtwork && themeColor == CompactAndroidAccent
    val originalScheme = rememberAppColorScheme(darkTheme, themeColor, themeColorFromArtwork, dynamicColor)
    val baseColorScheme =
        remember(originalScheme, darkTheme, isTv, defaultAccent) {
            if (isTv) originalScheme else originalScheme.compactAndroidColors(darkTheme, defaultAccent)
        }
    val originalPlayerScheme =
        if (darkTheme) originalScheme else rememberAppColorScheme(true, themeColor, themeColorFromArtwork, dynamicColor)
    val playerDarkColorScheme =
        remember(originalPlayerScheme, isTv, defaultAccent) {
            if (isTv) originalPlayerScheme else originalPlayerScheme.compactAndroidColors(true, defaultAccent)
        }

    val colorScheme =
        remember(baseColorScheme, pureBlack, darkTheme) {
            if (darkTheme && pureBlack) {
                baseColorScheme.pureBlack()
            } else {
                baseColorScheme
            }
        }

    val motionScheme = remember { MotionScheme.expressive() }
    val animatedColorScheme = animateColorScheme(colorScheme, motionScheme)
    val background = colorScheme.surface.toArgb()
    DisposableEffect(context, background) {
        context.findActivity()?.window?.setBackgroundDrawable(background.toDrawable())
        onDispose { }
    }

    CompositionLocalProvider(
        LocalPlayerDarkThemeColorScheme provides playerDarkColorScheme,
        LocalCompactAndroidVisuals provides !isTv,
    ) {
        MaterialExpressiveTheme(
            colorScheme = animatedColorScheme,
            typography = getAppTypography(),
            shapes = if (isTv) MetrolistShapes else CompactAndroidShapes,
            motionScheme = motionScheme,
        ) {
            CompositionLocalProvider(LocalIsTv provides isTv) {
                MetrolistHapticsProvider {
                    FocusOutlineProvider(enabled = isTv, content = content)
                }
            }
        }
    }
}

private val CompactAndroidAccent = Color(0xFFE5092A)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val CompactAndroidShapes =
    Shapes(
        extraSmall = RoundedCornerShape(5.dp).morphSafe(),
        small = RoundedCornerShape(8.dp).morphSafe(),
        medium = RoundedCornerShape(10.dp).morphSafe(),
        large = RoundedCornerShape(14.dp).morphSafe(),
        extraLarge = RoundedCornerShape(22.dp).morphSafe(),
    ).run {
        copy(
            largeIncreased = largeIncreased.morphSafe(),
            extraLargeIncreased = extraLargeIncreased.morphSafe(),
            extraExtraLarge = extraExtraLarge.morphSafe(),
        )
    }

private fun ColorScheme.compactAndroidColors(
    dark: Boolean,
    defaultAccent: Boolean,
): ColorScheme {
    val canvas = if (dark) Color(0xFF0C0F14) else Color.White
    val element = if (dark) Color(0xFF2B3036) else Color(0xFFF1F2F6)
    val foreground = if (dark) Color(0xFFF5F5F5) else Color(0xFF1E1E1E)
    val muted = if (dark) Color(0xFFBBC1C8) else Color(0xFF555A62)
    val edge = if (dark) Color(0xFF454B54) else Color(0xFFD9DCE3)
    val accent = if (dark) Color(0xFFFF6277) else CompactAndroidAccent
    return copy(
        background = canvas,
        surface = canvas,
        surfaceDim = canvas,
        surfaceBright = canvas,
        surfaceContainerLowest = canvas,
        surfaceContainerLow = canvas,
        surfaceContainer = element,
        surfaceContainerHigh = element,
        surfaceContainerHighest = element,
        surfaceVariant = element,
        onBackground = foreground,
        onSurface = foreground,
        onSurfaceVariant = muted,
        outline = muted,
        outlineVariant = edge,
        primary = if (defaultAccent) accent else primary,
        onPrimary =
            if (defaultAccent) {
                if (dark) canvas else Color.White
            } else {
                onPrimary
            },
        secondary = if (defaultAccent) foreground else secondary,
        onSecondary = if (defaultAccent) canvas else onSecondary,
        secondaryContainer = if (defaultAccent) element else secondaryContainer,
        onSecondaryContainer = if (defaultAccent) foreground else onSecondaryContainer,
        tertiary = if (defaultAccent) accent else tertiary,
        onTertiary =
            if (defaultAccent) {
                if (dark) canvas else Color.White
            } else {
                onTertiary
            },
    )
}

@Composable
private fun rememberAppColorScheme(
    darkTheme: Boolean,
    themeColor: Color,
    themeColorFromArtwork: Boolean,
    dynamicColor: Boolean,
): ColorScheme {
    val context = LocalContext.current
    val contrast = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) rememberSystemContrast(context) else 0f
    if (!dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return rememberDynamicColorScheme(themeColor, darkTheme, themeColorFromArtwork, contrast)
    }
    val paletteStyle = Settings.shared.themePaletteStyle
    val configuration = LocalConfiguration.current
    val wallpaperSeed = colorResource(android.R.color.system_accent1_500)
    return remember(context, configuration, darkTheme, contrast, paletteStyle, wallpaperSeed) {
        val generated = { themeColorScheme(wallpaperSeed, darkTheme, paletteStyle, contrast.toDouble()) }
        if (shouldUseSystemDynamicColors(paletteStyle, wallpaperSeed)) {
            systemDynamicColorScheme(context, darkTheme).orIfIllegible(darkTheme) {
                Timber.w("System dynamic colors are illegible on %s; generating from the wallpaper seed", Build.MANUFACTURER)
                generated()
            }
        } else {
            generated()
        }
    }
}

/** Kept out of [MetrolistTheme], because opening the player or an artist changes these values and would recompose the whole app. */
@Composable
private fun SystemBarIconContrast(darkTheme: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    val lightStatusBars = SystemBarAppearance.playerLightStatusBars ?: (!darkTheme && SystemBarAppearance.imageOwners == 0)
    SideEffect {
        context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightStatusBars
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
private fun rememberSystemContrast(context: Context): Float {
    val modeManager = remember(context) { context.getSystemService(UiModeManager::class.java) }
    var contrast by remember(modeManager) { mutableFloatStateOf(modeManager.contrast) }
    DisposableEffect(modeManager) {
        val listener = UiModeManager.ContrastChangeListener { contrast = it }
        modeManager.addContrastChangeListener(context.mainExecutor, listener)
        contrast = modeManager.contrast
        onDispose { modeManager.removeContrastChangeListener(listener) }
    }
    return contrast
}

fun Bitmap.extractThemeColor(): Color = ThemeColorExtractor().extractSeedColor(this)

internal object SystemBarAppearance {
    var imageOwners by mutableIntStateOf(0)
    var playerLightStatusBars by mutableStateOf<Boolean?>(null)
}
