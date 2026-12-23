package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/*
 * TahaNG design system — "Obsidian Aurora".
 * Hand-built from scratch: ink-black surfaces, aurora-mint signal, ion-violet depth and a
 * single warm gold spark. No dynamic colour, no stock Material palette.
 */

// ── Brand primitives ────────────────────────────────────────────────────────────
val TahaMint = Color(0xFF3EF2B5)
val TahaMintDeep = Color(0xFF00856A)
val TahaViolet = Color(0xFF8B7CFF)
val TahaVioletDeep = Color(0xFF5A4BFF)
val TahaGold = Color(0xFFFFC96B)
val TahaInk = Color(0xFF07090F)
val TahaInkRaised = Color(0xFF0E131E)
val TahaPaper = Color(0xFFF6F8FC)

// ── Typography ──────────────────────────────────────────────────────────────────
val TahaDisplayFamily = FontFamily(
    Font(R.font.taha_display, FontWeight.Normal),
    Font(R.font.taha_display, FontWeight.Medium),
    Font(R.font.taha_display, FontWeight.SemiBold),
    Font(R.font.taha_display, FontWeight.Bold),
)
val TahaTextFamily = FontFamily(
    Font(R.font.taha_text, FontWeight.Normal),
    Font(R.font.taha_text, FontWeight.Medium),
    Font(R.font.taha_text, FontWeight.SemiBold),
    Font(R.font.taha_text, FontWeight.Bold),
)

private val TahaTypography = Typography(
    displayLarge = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 54.sp, lineHeight = 58.sp, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 42.sp, lineHeight = 48.sp, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.6).sp),
    headlineLarge = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, lineHeight = 32.sp, letterSpacing = (-0.35).sp),
    headlineSmall = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 28.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontFamily = TahaDisplayFamily, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 26.sp, letterSpacing = (-0.1).sp),
    titleMedium = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    titleSmall = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.05.sp),
    bodyMedium = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.1.sp),
    bodySmall = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.15.sp),
    labelLarge = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontFamily = TahaTextFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp),
)

// ── Shapes ──────────────────────────────────────────────────────────────────────
private val TahaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

// ── Colour schemes ──────────────────────────────────────────────────────────────
private val LightColor = lightColorScheme(
    primary = TahaMintDeep,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC6F8E7),
    onPrimaryContainer = Color(0xFF00241C),
    secondary = TahaVioletDeep,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5E0FF),
    onSecondaryContainer = Color(0xFF160A63),
    tertiary = Color(0xFF9A6500),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE2B5),
    onTertiaryContainer = Color(0xFF301D00),
    error = Color(0xFFD92D4B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDADF),
    onErrorContainer = Color(0xFF40000D),
    background = TahaPaper,
    onBackground = Color(0xFF0B1220),
    surface = Color(0xFFFBFCFE),
    onSurface = Color(0xFF0B1220),
    surfaceVariant = Color(0xFFE4E9F2),
    onSurfaceVariant = Color(0xFF45526A),
    outline = Color(0xFF8592A8),
    outlineVariant = Color(0xFFD5DDEA),
    inverseSurface = Color(0xFF101827),
    inverseOnSurface = Color(0xFFEEF2FA),
    inversePrimary = TahaMint,
    scrim = Color(0xFF000000),
    surfaceTint = TahaMintDeep,
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDCE2EE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F6FB),
    surfaceContainer = Color(0xFFEDF1F8),
    surfaceContainerHigh = Color(0xFFE7ECF5),
    surfaceContainerHighest = Color(0xFFE0E7F1),
)

private val DarkColor = darkColorScheme(
    primary = TahaMint,
    onPrimary = Color(0xFF00352A),
    primaryContainer = Color(0xFF0D5142),
    onPrimaryContainer = Color(0xFFA9F8DE),
    secondary = Color(0xFFA79EFF),
    onSecondary = Color(0xFF1C0F7A),
    secondaryContainer = Color(0xFF2E2466),
    onSecondaryContainer = Color(0xFFE3DEFF),
    tertiary = TahaGold,
    onTertiary = Color(0xFF402C00),
    tertiaryContainer = Color(0xFF5A3F08),
    onTertiaryContainer = Color(0xFFFFE3B0),
    error = Color(0xFFFF6B86),
    onError = Color(0xFF4A0014),
    errorContainer = Color(0xFF7A0B2A),
    onErrorContainer = Color(0xFFFFD9E0),
    background = TahaInk,
    onBackground = Color(0xFFEAF0FA),
    surface = Color(0xFF0B0F18),
    onSurface = Color(0xFFEAF0FA),
    surfaceVariant = Color(0xFF1A2233),
    onSurfaceVariant = Color(0xFFA8B4C9),
    outline = Color(0xFF5B6882),
    outlineVariant = Color(0xFF263149),
    inverseSurface = Color(0xFFEAF0FA),
    inverseOnSurface = Color(0xFF0B0F18),
    inversePrimary = Color(0xFF006B55),
    scrim = Color(0xFF000000),
    surfaceTint = TahaMint,
    surfaceBright = Color(0xFF1D2739),
    surfaceDim = Color(0xFF06080D),
    surfaceContainerLowest = Color(0xFF06080D),
    surfaceContainerLow = Color(0xFF0A0E16),
    surfaceContainer = TahaInkRaised,
    surfaceContainerHigh = Color(0xFF141B2B),
    surfaceContainerHighest = Color(0xFF1B2437),
)

// ── Extended palette ────────────────────────────────────────────────────────────
@Immutable
data class TahaPalette(
    val isDark: Boolean,
    val auroraMint: Color,
    val auroraViolet: Color,
    val auroraGold: Color,
    val dockSurface: Color,
    val dockTrack: Color,
    val cardSurface: Color,
    val cardSelected: Color,
    val cardBorder: Color,
    val cardBorderSelected: Color,
    val cardGlow: Color,
    val chipSurface: Color,
    val auroraTop: Color,
    val auroraBottom: Color,
    val gradient: List<Color>,
)

private val LightTahaPalette = TahaPalette(
    isDark = false,
    auroraMint = TahaMintDeep,
    auroraViolet = TahaVioletDeep,
    auroraGold = Color(0xFFB87300),
    dockSurface = Color(0xFF0B1220),
    dockTrack = Color(0xFF101A2B),
    cardSurface = Color(0xFFFFFFFF),
    cardSelected = Color(0xFFEFFBF6),
    cardBorder = Color(0xFFE1E8F2),
    cardBorderSelected = TahaMintDeep,
    cardGlow = TahaMintDeep.copy(alpha = 0.16f),
    chipSurface = Color(0xFFF0F3FA),
    auroraTop = Color(0x333EF2B5),
    auroraBottom = Color(0x2E8B7CFF),
    gradient = listOf(Color(0xFF00A982), Color(0xFF46B8FF)),
)

private val DarkTahaPalette = TahaPalette(
    isDark = true,
    auroraMint = TahaMint,
    auroraViolet = TahaViolet,
    auroraGold = TahaGold,
    dockSurface = Color(0xFF0F1626),
    dockTrack = Color(0xFF111A2B),
    cardSurface = Color(0xFF0F1420),
    cardSelected = Color(0xFF10241F),
    cardBorder = Color(0xFF1C2639),
    cardBorderSelected = Color(0xFF2C8F76),
    cardGlow = TahaMint.copy(alpha = 0.20f),
    chipSurface = Color(0xFF161F31),
    auroraTop = Color(0x333EF2B5),
    auroraBottom = Color(0x388B7CFF),
    gradient = listOf(TahaMint, Color(0xFF54C8FF)),
)

val LocalTahaPalette = compositionLocalOf { DarkTahaPalette }

// ── Legacy semantic aliases kept for call sites across the app ──────────────────
val colorPing = TahaMint
val colorPingRed = Color(0xFFFF6B86)
val colorConfigType = Color(0xFFA79EFF)
val colorFabActive = TahaMint
val colorFabInactiveLight = Color(0xFF9AA7BC)
val colorFabInactiveDark = Color(0xFF3B4559)
val dividerColorLight = Color(0xFFE1E8F3)
val dividerColorDark = Color(0xFF1B2436)

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    // TahaNG ships its own hand-built palette; dynamic wallpaper colour is intentionally off.
    private val _dynamicColorEnabled = MutableStateFlow(false)
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        // Reserved: brand palette stays locked so the aurora identity never drifts.
        _dynamicColorEnabled.value = false
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value = false
    }
}

@Composable
fun resolveDarkTheme(): Boolean {
    val mode by ThemeManager.themeMode.collectAsState()
    return when (mode) {
        "1" -> false
        "2" -> true
        else -> isSystemInDarkTheme()
    }
}

val LocalDarkTheme = compositionLocalOf { false }

/** Ambient aurora wash painted behind every screen that opts in. */
@Composable
fun TahaAuroraBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalTahaPalette.current
    val base = MaterialTheme.colorScheme.background
    Canvas(modifier = modifier.fillMaxSize().background(base)) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(palette.auroraTop, Color.Transparent),
                center = Offset(w * 0.12f, h * 0.06f),
                radius = w * 0.95f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(palette.auroraBottom, Color.Transparent),
                center = Offset(w * 0.92f, h * 0.62f),
                radius = w * 1.05f
            )
        )
        // Hairline horizon so the list feels anchored instead of floating.
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, palette.auroraMint.copy(alpha = 0.04f)),
                startY = h * 0.55f,
                endY = h
            )
        )
    }
}

@Composable
fun AppTheme(
    darkTheme: Boolean = resolveDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColor else LightColor
    val palette = if (darkTheme) DarkTahaPalette else LightTahaPalette
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalTahaPalette provides palette,
        LocalAppNotification provides AppNotificationManager
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TahaTypography,
            shapes = TahaShapes
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNotificationBridge()
                content()
            }
        }
    }
}
