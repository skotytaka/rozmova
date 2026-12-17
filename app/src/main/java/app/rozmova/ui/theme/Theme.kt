package app.rozmova.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Palette {
    val Void = Color(0xFF0B0F19)
    val Panel = Color(0xFF111827)
    val Card = Color(0xFF161F33)
    val CardHover = Color(0xFF1D2842)
    val Border = Color(0x24CBD5E1)
    val Text = Color(0xFFF1F5F9)
    val Muted = Color(0xFF94A3B8)
    val Faint = Color(0xFF64748B)
    val Emerald = Color(0xFF34D399)
    val EmeraldSoft = Color(0xFF6EE7B7)
    val Cyan = Color(0xFF22D3EE)
    val CyanSoft = Color(0xFFA5F3FC)
    val Amber = Color(0xFFFBBF24)
    val Rose = Color(0xFFFB7185)
    val Ink = Color(0xFF020617)

    val Accent = Brush.horizontalGradient(listOf(Emerald, Cyan))
    val Warm = Brush.horizontalGradient(listOf(Amber, Rose))
    val Progress = Brush.horizontalGradient(listOf(Emerald, Cyan, Amber))
}

private val colors = darkColorScheme(
    primary = Palette.Emerald,
    onPrimary = Palette.Ink,
    secondary = Palette.Cyan,
    onSecondary = Palette.Ink,
    tertiary = Palette.Amber,
    background = Palette.Void,
    onBackground = Palette.Text,
    surface = Palette.Panel,
    onSurface = Palette.Text,
    surfaceVariant = Palette.Card,
    onSurfaceVariant = Palette.Muted,
    surfaceContainer = Palette.Panel,
    surfaceContainerHigh = Palette.Card,
    surfaceContainerHighest = Palette.CardHover,
    surfaceContainerLow = Palette.Panel,
    outline = Palette.Border,
    outlineVariant = Palette.Border,
    error = Palette.Rose,
)

private val base = Typography()

private val typography = Typography(
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 19.sp),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
    bodyLarge = base.bodyLarge.copy(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = base.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = base.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold),
    labelSmall = base.labelSmall.copy(fontWeight = FontWeight.SemiBold),
)

val Mono = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)

private val shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun RozmovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes) {
        // Screens draw on a plain background rather than a Surface, so set the default text colour here.
        CompositionLocalProvider(LocalContentColor provides Palette.Text, content = content)
    }
}
