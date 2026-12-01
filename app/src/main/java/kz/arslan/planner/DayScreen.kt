package kz.arslan.planner

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.key
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DayScreen(
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    tasks: List<Task>,
    done: Set<String>,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit
) {
    val p = LocalPalette.current
    val dayTasks = tasks.filter { it.occursOn(date) }.sortedBy { it.time }
    val doneCount = dayTasks.count { doneKey(it.id, date) in done }
    val today = LocalDate.now()

    Column(Modifier.fillMaxSize().gridBackground(p.grid).padding(horizontal = 12.dp)) {
        Spacer(Modifier.height(10.dp))

        // --- Шапка с датой ---
        Row(
            Modifier.fillMaxWidth().border(1.5.dp, p.fg).background(p.panel)
                .brackets(p.fg).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudIconButton(R.drawable.ic_left, "Предыдущий день") { onDateChange(date.minusDays(1)) }
            Spacer(Modifier.width(10.dp))
            AnimatedContent(
                targetState = date,
                transitionSpec = {
                    val dir = if (targetState.isAfter(initialState)) 1 else -1
                    (slideInHorizontally(tween(260)) { w -> dir * w / 3 } + fadeIn(tween(260))) togetherWith
                        (slideOutHorizontally(tween(200)) { w -> -dir * w / 3 } + fadeOut(tween(200)))
                },
                modifier = Modifier.weight(1f),
                label = "dateHeader"
            ) { d ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        pad2(d.dayOfMonth), color = p.fg, fontFamily = Mono,
                        fontWeight = FontWeight.ExtraBold, fontSize = 50.sp, lineHeight = 50.sp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(dayTitle(d).uppercase(), color = p.fg, fontFamily = Mono,
                            fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("${monthGenitive(d).uppercase()} ${d.year}", color = p.fg,
                            fontFamily = Mono, fontSize = 11.sp)
                        HudCaption("D${d.dayOfYear}/${d.lengthOfYear()} · W${weekOf(d)}")
                    }
                }
            }
            HudIconButton(R.drawable.ic_right, "Следующий день") { onDateChange(date.plusDays(1)) }
        }

        if (date != today) {
            Text(
                "<< ВЕРНУТЬСЯ К СЕГОДНЯ", color = p.fg, fontFamily = Mono,
                fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp,
                modifier = Modifier.hudClick { onDateChange(today) }.padding(vertical = 8.dp)
            )
        } else {
            Spacer(Modifier.height(10.dp))
        }

        ProgressSegments(doneCount, dayTasks.size)
        Spacer(Modifier.height(10.dp))

        key(date) {
            if (dayTasks.isEmpty()) {
                Appear(0) { EmptyState() }
            } else {
                HudCaption("// ОЧЕРЕДЬ ЗАДАЧ [${pad2(dayTasks.size)}]")
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    itemsIndexed(dayTasks, key = { _, t -> t.id }) { i, t ->
                        Box(Modifier.animateItemPlacement(spring(dampingRatio = 0.8f, stiffness = 380f))) {
                            Appear(i) {
                                TaskRow(
                                    index = i + 1,
                                    task = t,
                                    isDone = doneKey(t.id, date) in done,
                                    onToggle = { onToggle(t) },
                                    onEdit = { onEdit(t) },
                                    onDelete = { onDelete(t) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Полоса прогресса из сегментов: один сегмент = одна задача */
@Composable
fun ProgressSegments(done: Int, total: Int) {
    val p = LocalPalette.current
    val percent = animatedInt(if (total == 0) 0 else done * 100 / total)
    Column(Modifier.fillMaxWidth().border(1.dp, p.line).background(p.panel).padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HudCaption("ПРОГРЕСС ДНЯ")
            Spacer(Modifier.weight(1f))
            Text("${pad2(done)}/${pad2(total)} · $percent%", color = p.fg, fontFamily = Mono,
                fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier.fillMaxWidth().height(14.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (total == 0) {
                Box(Modifier.weight(1f).fillMaxHeight().border(1.dp, p.line).hatch(p.line))
            } else if (total > 20) {
                val f by animateFloatAsState(done.toFloat() / total, tween(400), label = "bar")
                Box(Modifier.weight(1f).fillMaxHeight().border(1.dp, p.fg)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(p.fg))
                }
            } else {
                repeat(total) { i ->
                    val f by animateFloatAsState(
                        if (i < done) 1f else 0f, tween(300, delayMillis = i * 40), label = "seg"
                    )
                    Box(Modifier.weight(1f).fillMaxHeight().border(1.dp, p.fg)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(p.fg))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxWidth().border(1.dp, p.line).background(p.panel).padding(16.dp)
    ) {
        Text("> ЗАДАЧ НА ЭТОТ ДЕНЬ НЕТ", color = p.fg, fontFamily = Mono,
            fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("> НАЖМИ [+ НОВАЯ] ", color = p.dim, fontFamily = Mono)
            BlinkingCursor()
        }
        Spacer(Modifier.height(10.dp))
        HudStripe(height = 4.dp)
        Spacer(Modifier.height(6.dp))
        HudCaption("STATUS: IDLE · QUEUE: 00")
    }
}

/** Карточка задачи с анимацией выполнения */
@Composable
fun TaskRow(
    index: Int,
    task: Task,
    isDone: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalPalette.current
    val haptic = LocalHapticFeedback.current
    val progress by animateFloatAsState(if (isDone) 1f else 0f, tween(350), label = "done")

    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min)
            .hudClick(pressScale = 0.98f, onClick = onEdit)
            .border(1.dp, if (isDone) p.line else p.fg)
            .background(p.panel)
    ) {
        // цветная полоса категории
        Box(Modifier.width(6.dp).fillMaxHeight().background(task.category.color))
        Column(Modifier.weight(1f).padding(10.dp).alpha(1f - 0.45f * progress)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("#${pad2(index)}", color = p.dim, fontFamily = Mono,
                    fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Spacer(Modifier.width(6.dp))
                Text(task.time.toString(), color = p.fg, fontFamily = Mono,
                    fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Spacer(Modifier.width(6.dp))
                HudTag(task.category.code, task.category.color)
                Spacer(Modifier.width(4.dp))
                HudTag(task.repeat.code)
                if (task.remind) {
                    Spacer(Modifier.width(4.dp))
                    HudTag("ALRM", filled = true)
                }
            }
            Spacer(Modifier.height(4.dp))
            // название, которое зачёркивается анимированной линией
            Text(
                task.title, color = p.fg, fontFamily = Mono, fontSize = 15.sp, maxLines = 2,
                modifier = Modifier.drawWithContent {
                    drawContent()
                    if (progress > 0f) {
                        val y = size.height / 2
                        drawLine(p.fg, Offset(0f, y), Offset(size.width * progress, y), 2.dp.toPx())
                    }
                }
            )
            AnimatedVisibility(
                visible = isDone,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Text("> ВЫПОЛНЕНО [OK]", color = task.category.color, fontFamily = Mono,
                    fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 2.sp,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
        Column(
            Modifier.fillMaxHeight().padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DoneBox(isDone) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            }
            Spacer(Modifier.height(8.dp))
            Icon(
                painterResource(R.drawable.ic_trash), contentDescription = "Удалить",
                tint = p.dim, modifier = Modifier.size(24.dp).hudClick(pressScale = 0.8f, onClick = onDelete).padding(2.dp)
            )
        }
    }
}

/** Свой чекбокс: квадрат заполняется «пружиной», а весь блок вздрагивает */
@Composable
fun DoneBox(checked: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val fill by animateFloatAsState(
        if (checked) 1f else 0f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "fill"
    )
    val pulse = remember { Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(checked) {
        if (!first && checked) {
            pulse.snapTo(1.35f)
            pulse.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
        }
        first = false
    }
    Box(
        Modifier.size(30.dp)
            .graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }
            .hudClick(pressScale = 0.85f, onClick = onClick)
            .border(2.dp, p.fg),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.fillMaxSize().padding(3.dp)
                .graphicsLayer { scaleX = fill; scaleY = fill }
                .background(p.fg),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_check), contentDescription = null,
                tint = p.bg, modifier = Modifier.size(18.dp))
        }
    }
}
