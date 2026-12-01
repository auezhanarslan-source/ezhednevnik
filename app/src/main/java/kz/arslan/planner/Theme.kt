package kz.arslan.planner

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Свой шрифт: JetBrains Mono (моноширинный, с кириллицей) */
val Mono = FontFamily(
    Font(R.font.jbm_regular, FontWeight.Normal),
    Font(R.font.jbm_bold, FontWeight.Bold),
    Font(R.font.jbm_extrabold, FontWeight.ExtraBold)
)

/** Палитра: всё чёрно-белое, цвет только у категорий */
data class Palette(
    val dark: Boolean,
    val bg: Color,      // фон
    val panel: Color,   // фон панелей
    val fg: Color,      // основной (текст, рамки)
    val dim: Color,     // приглушённый текст
    val line: Color,    // второстепенные линии
    val grid: Color     // сетка на фоне
)

val DarkPalette = Palette(
    dark = true,
    bg = Color(0xFF000000), panel = Color(0xFF0C0C0C), fg = Color(0xFFFFFFFF),
    dim = Color(0xFF8C8C8C), line = Color(0xFF3D3D3D), grid = Color(0x16FFFFFF)
)

val LightPalette = Palette(
    dark = false,
    bg = Color(0xFFECECE6), panel = Color(0xFFFFFFFF), fg = Color(0xFF000000),
    dim = Color(0xFF666666), line = Color(0xFFB5B5B5), grid = Color(0x14000000)
)

val LocalPalette = compositionLocalOf { DarkPalette }

private fun mono(t: TextStyle) = t.copy(fontFamily = Mono)
private val base = Typography()
private val MonoTypography = Typography(
    displayLarge = mono(base.displayLarge), displayMedium = mono(base.displayMedium),
    displaySmall = mono(base.displaySmall), headlineLarge = mono(base.headlineLarge),
    headlineMedium = mono(base.headlineMedium), headlineSmall = mono(base.headlineSmall),
    titleLarge = mono(base.titleLarge), titleMedium = mono(base.titleMedium),
    titleSmall = mono(base.titleSmall), bodyLarge = mono(base.bodyLarge),
    bodyMedium = mono(base.bodyMedium), bodySmall = mono(base.bodySmall),
    labelLarge = mono(base.labelLarge), labelMedium = mono(base.labelMedium),
    labelSmall = mono(base.labelSmall)
)

private val Square = RoundedCornerShape(0.dp)

@Composable
fun PlannerTheme(dark: Boolean, content: @Composable () -> Unit) {
    val t = if (dark) DarkPalette else LightPalette
    val bg by animateColorAsState(t.bg, tween(450), label = "bg")
    val panel by animateColorAsState(t.panel, tween(450), label = "panel")
    val fg by animateColorAsState(t.fg, tween(450), label = "fg")
    val dim by animateColorAsState(t.dim, tween(450), label = "dim")
    val line by animateColorAsState(t.line, tween(450), label = "line")
    val grid by animateColorAsState(t.grid, tween(450), label = "grid")
    val p = Palette(dark, bg, panel, fg, dim, line, grid)
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.fg, onPrimary = p.bg, background = p.bg, onBackground = p.fg,
            surface = p.panel, onSurface = p.fg, surfaceVariant = p.line,
            onSurfaceVariant = p.dim, outline = p.line
        )
    } else {
        lightColorScheme(
            primary = p.fg, onPrimary = p.bg, background = p.bg, onBackground = p.fg,
            surface = p.panel, onSurface = p.fg, surfaceVariant = p.line,
            onSurfaceVariant = p.dim, outline = p.line
        )
    }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(
            colorScheme = scheme,
            typography = MonoTypography,
            shapes = Shapes(Square, Square, Square, Square, Square),
            content = content
        )
    }
}
