package uz.cyber.alu4bit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AluColors {
    val Background = Color(0xFF090E1A)
    val Surface = Color(0xFF111827)
    val SurfaceElevated = Color(0xFF1A2336)
    val SurfaceBorder = Color(0xFF28354E)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)

    val CyanSignal = Color(0xFF22D3EE)     // HIGH logic signal (1)
    val LowSignal = Color(0xFF475569)      // LOW logic signal (0)
    val EmeraldOk = Color(0xFF10B981)      // Verified / Zero / Pass
    val AmberCarry = Color(0xFFF59E0B)     // Carry / Ripple / Warning
    val LedRed = Color(0xFFEF4444)         // 7-Segment LED / Overflow / Alert
    val LedRedDim = Color(0xFF2B1319)      // Unlit 7-Segment LED track
    val VioletGate = Color(0xFFA78BFA)     // XOR / OpCode / Logic highlight

    val KMapGroupPalette = listOf(
        Color(0xFF22D3EE),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFFA78BFA),
        Color(0xFFF472B6),
        Color(0xFF38BDF8)
    )
}

private val AluDarkColorScheme = darkColorScheme(
    primary = AluColors.CyanSignal,
    onPrimary = AluColors.Background,
    secondary = AluColors.EmeraldOk,
    onSecondary = AluColors.Background,
    tertiary = AluColors.AmberCarry,
    background = AluColors.Background,
    onBackground = AluColors.TextPrimary,
    surface = AluColors.Surface,
    onSurface = AluColors.TextPrimary,
    surfaceVariant = AluColors.SurfaceElevated,
    onSurfaceVariant = AluColors.TextSecondary,
    outline = AluColors.SurfaceBorder,
    error = AluColors.LedRed
)

private val AluTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp,
        color = AluColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AluColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = AluColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    )
)

@Composable
fun Alu4BitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AluDarkColorScheme,
        typography = AluTypography,
        content = content
    )
}
