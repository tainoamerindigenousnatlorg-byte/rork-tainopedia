package app.rork.d609zls1lwp1q8x7tivy3.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.d609zls1lwp1q8x7tivy3.R

object Brand {
    val Ivory = Color(0xFFFBF7EC)
    val Paper = Color(0xFFFFFDF7)
    val Field = Color(0xFFF3EFDF)
    val Ink = Color(0xFF14301F)
    val InkSoft = Color(0xFF56614F)
    val Forest = Color(0xFF1F4D2E)
    val ForestDeep = Color(0xFF0B3320)
    val Leaf = Color(0xFFDDEBD3)
    val Turquoise = Color(0xFF12747A)
    val Gold = Color(0xFFE5AE2D)
    val GoldSoft = Color(0xFFFBE6A6)
    val Clay = Color(0xFF8A4B24)
    val Hairline = Color(0xFFE2DCC8)
}

val Serif = FontFamily(
    Font(R.font.source_serif_bold, FontWeight.Bold),
    Font(R.font.source_serif_semibold, FontWeight.SemiBold),
    Font(R.font.source_serif_italic, FontWeight.Normal, FontStyle.Italic),
)
val Sans = FontFamily(
    Font(R.font.source_sans_regular, FontWeight.Normal),
    Font(R.font.source_sans_semibold, FontWeight.SemiBold),
)

private fun serif(size: Int, line: Int, weight: FontWeight = FontWeight.Bold) = TextStyle(fontFamily = Serif, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)
private fun sans(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(fontFamily = Sans, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private val type = Typography(
    displaySmall = serif(34, 40),
    headlineLarge = serif(32, 38),
    headlineMedium = serif(25, 31),
    headlineSmall = serif(23, 28),
    titleLarge = serif(20, 25),
    titleMedium = serif(18, 23),
    titleSmall = sans(16, 21, FontWeight.SemiBold),
    bodyLarge = sans(17, 24),
    bodyMedium = sans(16, 22),
    bodySmall = sans(14, 19),
    labelLarge = sans(16, 20, FontWeight.SemiBold),
    labelMedium = sans(14, 18, FontWeight.SemiBold),
    labelSmall = sans(13, 17, FontWeight.SemiBold),
)

private val colors = lightColorScheme(
    primary = Brand.Forest, onPrimary = Brand.Paper, primaryContainer = Brand.Leaf, onPrimaryContainer = Brand.ForestDeep,
    secondary = Brand.Turquoise, onSecondary = Color.White, secondaryContainer = Brand.Leaf, onSecondaryContainer = Brand.ForestDeep,
    tertiary = Brand.Gold, onTertiary = Brand.Ink, tertiaryContainer = Brand.GoldSoft, onTertiaryContainer = Brand.Ink,
    background = Brand.Ivory, onBackground = Brand.Ink, surface = Brand.Ivory, onSurface = Brand.Ink,
    surfaceVariant = Brand.Field, onSurfaceVariant = Brand.InkSoft, surfaceTint = Color.Transparent,
    surfaceContainerLowest = Brand.Paper, surfaceContainerLow = Brand.Paper, surfaceContainer = Brand.Paper,
    surfaceContainerHigh = Brand.Paper, surfaceContainerHighest = Brand.Field,
    outline = Color(0xFF8B907C), outlineVariant = Brand.Hairline, error = Color(0xFF9B2C1F),
    inverseSurface = Brand.ForestDeep, inverseOnSurface = Brand.Paper, inversePrimary = Brand.Gold,
)

/** TAINOPEDIA has one brand palette, so it does not follow wallpaper colors. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = type,
        shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(22.dp)),
        content = content,
    )
}
