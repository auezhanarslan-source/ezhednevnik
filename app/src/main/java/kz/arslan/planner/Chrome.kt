package kz.arslan.planner

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val clockFmt = DateTimeFormatter.ofPattern("HH:mm:ss")

/** Верхняя панель: название, живые часы, переключатель темы, бегущая строка */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TopBar(dark: Boolean, onToggleTheme: () -> Unit) {
    val p = LocalPalette.current
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(1000)
        }
    }
    val blink = now.second % 2 == 0

    Column(Modifier.fillMaxWidth().background(p.bg).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(10.dp).alpha(if (blink) 1f else 0.2f).background(p.fg))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "ЕЖЕДНЕВНИК", color = p.fg, fontFamily = Mono,
                    fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, letterSpacing = 2.sp
                )
                Text(
                    "SYS://PLANNER v2.0 · ${if (dark) "NIGHT" else "DAY"}_MODE · ONLINE",
                    color = p.dim, fontFamily = Mono, fontSize = 9.sp, letterSpacing = 1.sp
                )
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 10.dp)) {
                Text(
                    now.format(clockFmt), color = p.fg, fontFamily = Mono,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
                HudCaption("ЛОКАЛЬНОЕ ВРЕМЯ")
            }
            HudIconButton(R.drawable.ic_theme, "Сменить тему", size = 36.dp, onClick = onToggleTheme)
        }
        HudStripe()
        Text(
            "/// СИСТЕМА АКТИВНА /// ДИСЦИПЛИНА > МОТИВАЦИЯ /// НЕ ОТКЛАДЫВАЙ НА ЗАВТРА /// " +
                "ОДНА ЗАДАЧА ЗА РАЗ /// ПРОГРЕСС СОХРАНЁН /// ",
            color = p.dim, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.sp, maxLines = 1,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .basicMarquee(iterations = Int.MAX_VALUE)
        )
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(p.fg))
    }
}

/** Нижнее меню: 5 вкладок, выделение плавно едет за пальцем при свайпе */
@Composable
fun BottomBar(position: Float, onTab: (Int) -> Unit) {
    val p = LocalPalette.current
    val items = listOf(
        "ДЕНЬ" to R.drawable.ic_day,
        "МЕСЯЦ" to R.drawable.ic_calendar,
        "ИИ" to R.drawable.ic_ai,
        "СТАТЫ" to R.drawable.ic_stats,
        "НАСТР" to R.drawable.ic_settings
    )
    Column(Modifier.fillMaxWidth().background(p.bg).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(p.fg))
        BoxWithConstraints(Modifier.fillMaxWidth().height(60.dp)) {
            val tabWidth = maxWidth / items.size
            // «каретка» — залитый блок под выбранной вкладкой
            Box(
                Modifier.offset(x = tabWidth * position).width(tabWidth).fillMaxHeight()
                    .background(p.fg)
            )
            Row(Modifier.fillMaxSize()) {
                items.forEachIndexed { i, (label, icon) ->
                    // насколько каретка близко к вкладке: 1 — прямо под ней, 0 — далеко
                    val near = (1f - abs(position - i)).coerceIn(0f, 1f)
                    val color = lerp(p.fg, p.bg, near)
                    val selected = near > 0.5f
                    val bounce by animateFloatAsState(
                        if (selected) 1.18f else 1f,
                        spring(dampingRatio = 0.4f, stiffness = 500f),
                        label = "tabBounce"
                    )
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .hudClick(pressScale = 0.9f, haptic = true) { onTab(i) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painterResource(icon), contentDescription = label, tint = color,
                            modifier = Modifier.size(20.dp).graphicsLayer { scaleX = bounce; scaleY = bounce }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            label, color = color, fontFamily = Mono,
                            fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

/** Кнопка «новая задача» с двойной рамкой */
@Composable
fun NewTaskButton(onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(Modifier.hudClick(pressScale = 0.9f, haptic = true, onClick = onClick).border(1.5.dp, p.fg).padding(3.dp)) {
        Row(
            Modifier.background(p.fg).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.ic_plus), contentDescription = "Новая задача",
                tint = p.bg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("НОВАЯ", color = p.bg, fontFamily = Mono,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        }
    }
}

/** Текстовая кнопка в рамке: [ ОТМЕНА ] */
@Composable
fun HudTextButton(text: String, inverted: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        "[ $text ]",
        color = if (inverted) p.bg else p.fg,
        fontFamily = Mono, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
        modifier = Modifier
            .hudClick(enabled = enabled, pressScale = 0.92f, onClick = onClick)
            .alpha(if (enabled) 1f else 0.35f)
            .border(1.5.dp, p.fg)
            .background(if (inverted) p.fg else p.panel)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}

/** Диалоговое окно в стиле терминала */
@Composable
fun HudDialog(
    title: String,
    confirmText: String,
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
    val motion = LocalMotion.current
    val enter = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 320f)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RectangleShape,
        containerColor = p.panel,
        modifier = Modifier
            .graphicsLayer {
                translationY = (1f - enter.value) * 160f
                alpha = enter.value.coerceIn(0f, 1f)
            }
            .border(1.5.dp, p.fg).brackets(p.fg, 14.dp, 3.dp),
        title = {
            Column {
                Text(title, color = p.fg, fontFamily = Mono,
                    fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                HudStripe(height = 5.dp)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), content = content)
        },
        confirmButton = {
            HudTextButton(confirmText, inverted = true, enabled = confirmEnabled, onClick = onConfirm)
        },
        dismissButton = { HudTextButton("ОТМЕНА", onClick = onDismiss) }
    )
}
