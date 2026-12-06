package ir.pnifox.core.ui

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.pnifox.core.model.AccentColorPref
import ir.pnifox.core.model.AppLanguage
import ir.pnifox.core.model.ThemeModePref

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }
val LocalPnifoxDarkMode = compositionLocalOf { true }
val LocalTouchExplorationEnabled = compositionLocalOf { false }

@Composable
fun tr(en: String, fa: String): String =
    if (LocalAppLanguage.current == AppLanguage.PERSIAN) fa else en

/**
 * Futuristic Dark Glassmorphism & Spatial Neon Blue palette tokens.
 */
object PnifoxSpatialTokens {
    val BgMain = Color(0xFF101319)
    val BgSecondary = Color(0xFF171C25)
    val SurfaceElevated = Color(0xFF202733)
    val GlassSurface = Color(0xFF1A212E).copy(alpha = 0.88f)
    val GlassDock = Color(0xFF131821).copy(alpha = 0.94f)
    val ConsoleBg = Color(0xFF0B0F15)

    val AccentBlue = Color(0xFF278CFF)
    val AccentCyan = Color(0xFF32D5EE)
    val TextPrimary = Color(0xFFF4F6FA)
    val TextSecondary = Color(0xFFB0BAC8)
    val TextDisabled = Color(0xFF788392)

    val BorderSubtle = Color(0xFF2C3545)
    val BorderGlowBlue = Color(0xFF3A98FF)

    val Success = Color(0xFF35C98A)
    val Warning = Color(0xFFF4B65B)
    val Error = Color(0xFFF06B76)

    // Light-mode counterparts preserving high contrast & clean spatial surfaces
    val LightBgMain = Color(0xFFF3F6FB)
    val LightBgSecondary = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFEAEFF7)
    val LightTextPrimary = Color(0xFF0F172A)
    val LightTextSecondary = Color(0xFF475569)
    val LightBorder = Color(0xFFD5DEE9)
}

object PnifoxSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

object PnifoxRadius {
    val sm = 10.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 22.dp
    val pill = 999.dp
}

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private fun buildTypography(language: AppLanguage): Typography {
    val family = if (language == AppLanguage.PERSIAN) VazirmatnFontFamily else FontFamily.SansSerif
    return Typography(
        headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 29.sp),
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 18.5.sp, lineHeight = 24.sp),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 15.5.sp, lineHeight = 22.sp),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 18.sp),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, lineHeight = 15.5.sp),
    )
}

@Composable
fun PnifoxTheme(
    language: AppLanguage = AppLanguage.ENGLISH,
    themeMode: ThemeModePref = ThemeModePref.DARK,
    accentColor: AccentColorPref = AccentColorPref.SPATIAL_BLUE,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeModePref.SYSTEM -> isSystemInDarkTheme()
        ThemeModePref.LIGHT -> false
        ThemeModePref.DARK -> true
    }

    val primary = Color(accentColor.colorHex)
    val secondaryAccent = if (accentColor == AccentColorPref.TEAL) PnifoxSpatialTokens.AccentBlue else PnifoxSpatialTokens.AccentCyan
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFE3F0FF),
            secondary = secondaryAccent,
            onSecondary = Color(0xFF041C24),
            secondaryContainer = secondaryAccent.copy(alpha = 0.16f),
            onSecondaryContainer = Color(0xFFD6F9FF),
            tertiary = PnifoxSpatialTokens.Success,
            onTertiary = Color(0xFF042618),
            background = PnifoxSpatialTokens.BgMain,
            onBackground = PnifoxSpatialTokens.TextPrimary,
            surface = PnifoxSpatialTokens.BgSecondary,
            onSurface = PnifoxSpatialTokens.TextPrimary,
            surfaceVariant = PnifoxSpatialTokens.SurfaceElevated,
            onSurfaceVariant = PnifoxSpatialTokens.TextSecondary,
            outline = PnifoxSpatialTokens.BorderSubtle,
            error = PnifoxSpatialTokens.Error,
            onError = Color(0xFF280509),
            errorContainer = PnifoxSpatialTokens.Error.copy(alpha = 0.14f),
            onErrorContainer = Color(0xFFFFD8DC),
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.13f),
            onPrimaryContainer = Color(0xFF0D2F59),
            secondary = Color(0xFF0891B2),
            onSecondary = Color.White,
            tertiary = Color(0xFF10B981),
            onTertiary = Color.White,
            background = PnifoxSpatialTokens.LightBgMain,
            onBackground = PnifoxSpatialTokens.LightTextPrimary,
            surface = PnifoxSpatialTokens.LightBgSecondary,
            onSurface = PnifoxSpatialTokens.LightTextPrimary,
            surfaceVariant = PnifoxSpatialTokens.LightSurfaceElevated,
            onSurfaceVariant = PnifoxSpatialTokens.LightTextSecondary,
            outline = PnifoxSpatialTokens.LightBorder,
            error = Color(0xFFDC2626),
            onError = Color.White,
        )
    }

    val context = LocalContext.current
    val accessibilityManager = remember(context) {
        context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    }
    var touchExplorationEnabled by remember(accessibilityManager) {
        mutableStateOf(accessibilityManager?.isTouchExplorationEnabled == true)
    }
    DisposableEffect(accessibilityManager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { enabled ->
            touchExplorationEnabled = enabled
        }
        accessibilityManager?.addTouchExplorationStateChangeListener(listener)
        onDispose {
            accessibilityManager?.removeTouchExplorationStateChangeListener(listener)
        }
    }

    val layoutDir = if (language == AppLanguage.PERSIAN) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalAppLanguage provides language,
        LocalPnifoxDarkMode provides isDark,
        LocalTouchExplorationEnabled provides touchExplorationEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(language),
            content = content,
        )
    }
}
