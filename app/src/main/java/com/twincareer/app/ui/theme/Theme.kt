package com.twincareer.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Signature TwinCareer Brand Palette
val BrandSlate950 = Color(0xFF060A14)
val BrandSlate900 = Color(0xFF0F172A)
val BrandSlate800 = Color(0xFF1E293B)
val BrandSlate700 = Color(0xFF334155)
val BrandSlate500 = Color(0xFF64748B)
val BrandSlate300 = Color(0xFFCBD5E1)
val BrandSlate200 = Color(0xFFE2E8F0)
val BrandSlate100 = Color(0xFFF1F5F9)
val BrandSlate50 = Color(0xFFF8FAFC)

val BrandTeal700 = Color(0xFF0F766E)
val BrandTeal600 = Color(0xFF0D9488)
val BrandTeal400 = Color(0xFF2DD4BF)
val BrandTeal100 = Color(0xFFCCFBF1)
val BrandTeal50 = Color(0xFFF0FDFA)

val BrandEmerald600 = Color(0xFF059669)
val BrandEmerald500 = Color(0xFF10B981)
val BrandEmerald100 = Color(0xFFD1FAE5)
val BrandEmerald50 = Color(0xFFECFDF5)

val BrandIndigo600 = Color(0xFF4F46E5)
val BrandIndigo500 = Color(0xFF6366F1)
val BrandIndigo100 = Color(0xFFE0E7FF)
val BrandIndigo50 = Color(0xFFEEF2FF)

val BrandBlue600 = Color(0xFF2563EB)
val BrandBlue400 = Color(0xFF60A5FA)
val BrandBlue50 = Color(0xFFEFF6FF)

val BrandRose600 = Color(0xFFE11D48)
val BrandRose400 = Color(0xFFFB7185)
val BrandRose50 = Color(0xFFFFF1F2)

val BrandAmber600 = Color(0xFFD97706)
val BrandAmber400 = Color(0xFFFBBF24)
val BrandAmber50 = Color(0xFFFFFBEB)

private val LightColors = lightColorScheme(
    primary = BrandTeal600,
    onPrimary = Color.White,
    primaryContainer = BrandTeal50,
    onPrimaryContainer = BrandTeal700,
    secondary = BrandIndigo600,
    onSecondary = Color.White,
    secondaryContainer = BrandIndigo50,
    onSecondaryContainer = BrandIndigo600,
    tertiary = BrandBlue600,
    onTertiary = Color.White,
    background = BrandSlate100,
    onBackground = BrandSlate900,
    surface = Color.White,
    onSurface = BrandSlate900,
    surfaceVariant = BrandSlate50,
    onSurfaceVariant = BrandSlate500,
    outline = BrandSlate300,
    outlineVariant = BrandSlate200,
    error = BrandRose600,
    onError = Color.White,
    errorContainer = BrandRose50,
    onErrorContainer = BrandRose600,
)

private val DarkColors = darkColorScheme(
    primary = BrandTeal400,
    onPrimary = BrandSlate950,
    primaryContainer = Color(0xFF113536),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = Color(0xFF818CF8),
    onSecondary = BrandSlate950,
    secondaryContainer = Color(0xFF1F234B),
    onSecondaryContainer = Color(0xFFC7D2FE),
    tertiary = BrandBlue400,
    onTertiary = BrandSlate950,
    background = Color(0xFF090E1A),
    onBackground = BrandSlate100,
    surface = Color(0xFF111827),
    onSurface = BrandSlate100,
    surfaceVariant = Color(0xFF182235),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1F2D45),
    error = BrandRose400,
    onError = BrandSlate950,
    errorContainer = Color(0xFF3F1320),
    onErrorContainer = Color(0xFFFDA4AF),
)

private val TwinTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

@Composable
fun TwinCareerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = TwinTypography,
        content = content,
    )
}
