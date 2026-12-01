package kz.arslan.planner

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ====== Набор элементов стиля «HUD-терминал» ====== */

/** Сетка на фоне, как на миллиметровке */
fun Modifier.gridBackground(color: Color, step: Dp = 22.dp) = this.drawBehind {
    val s = step.toPx()
    var x = 0f
    while (x < size.width) {
        drawLine(color, Offset(x, 0f), Offset(x, size.height), 1f); x += s
    }
    var y = 0f
    while (y < size.height) {
        drawLine(color, Offset(0f, y), Offset(size.width, y), 1f); y += s
    }
}

/** Угловые скобки вокруг элемента, как прицел */
fun Modifier.brackets(color: Color, len: Dp = 10.dp, stroke: Dp = 2.dp) = this.drawWithContent {
    drawContent()
    val l = len.toPx()
    val w = stroke.toPx()
    val wd = size.width
    val ht = size.height
    drawRect(color, Offset(0f, 0f), Size(l, w)); drawRect(color, Offset(0f, 0f), Size(w, l))
    drawRect(color, Offset(wd - l, 0f), Size(l, w)); drawRect(color, Offset(wd - w, 0f), Size(w, l))
    drawRect(color, Offset(0f, ht - w), Size(l, w)); drawRect(color, Offset(0f, ht - l), Size(w, l))
    drawRect(color, Offset(wd - l, ht - w), Size(l, w)); drawRect(color, Offset(wd - w, ht - l), Size(w, l))
}

/** Косая штриховка */
fun Modifier.hatch(color: Color, step: Dp = 6.dp, stroke: Dp = 1.dp) = this.drawBehind {
    clipRect {
        val s = step.toPx()
        var x = -size.height
        while (x < size.width) {
            drawLine(color, Offset(x, size.height), Offset(x + size.height, 0f), stroke.toPx())
            x += s
        }
    }
}

/** Предупреждающая полоса (как на стройке) */
@Composable
fun HudStripe(modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val p = LocalPalette.current
    Box(modifier.fillMaxWidth().height(height).hatch(p.fg, step = 10.dp, stroke = 3.dp))
}

/** Мелкая подпись капсом */
@Composable
fun HudCaption(text: String, modifier: Modifier = Modifier, color: Color? = null) {
    val p = LocalPalette.current
    Text(
        text.uppercase(), modifier = modifier,
        color = color ?: p.dim, fontSize = 10.sp, letterSpacing = 2.sp,
        fontWeight = FontWeight.Bold, fontFamily = Mono
    )
}

/** Маленький тег в рамке: [EDU] [DAY] */
@Composable
fun HudTag(text: String, color: Color? = null, filled: Boolean = false) {
    val p = LocalPalette.current
    val c = color ?: p.fg
    val textColor = when {
        !filled -> c
        color == null -> p.bg
        else -> Color.Black
    }
    Text(
        text,
        modifier = Modifier.border(1.dp, c)
            .then(if (filled) Modifier.background(c) else Modifier)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        color = textColor, fontSize = 10.sp, letterSpacing = 1.sp,
        fontWeight = FontWeight.Bold, fontFamily = Mono
    )
}

/** Квадратная кнопка с иконкой */
@Composable
fun HudIconButton(
    icon: Int,
    description: String,
    inverted: Boolean = false,
    size: Dp = 40.dp,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    Box(
        Modifier.size(size).hudClick(pressScale = 0.88f, onClick = onClick)
            .border(1.5.dp, p.fg)
            .background(if (inverted) p.fg else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon), contentDescription = description,
            tint = if (inverted) p.bg else p.fg, modifier = Modifier.size(size / 2)
        )
    }
}

/** Мигающий курсор «_» */
@Composable
fun BlinkingCursor(fontSize: TextUnit = 16.sp) {
    val p = LocalPalette.current
    val t = rememberInfiniteTransition(label = "cursor")
    val a by t.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "cursorAlpha"
    )
    Text("_", color = p.fg, fontSize = fontSize, fontWeight = FontWeight.ExtraBold,
        fontFamily = Mono, modifier = Modifier.alpha(a))
}

fun pad2(n: Int) = n.toString().padStart(2, '0')
