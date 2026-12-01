package kz.arslan.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
    selected: LocalDate,
    tasks: List<Task>,
    done: Set<String>,
    onPick: (LocalDate) -> Unit
) {
    val p = LocalPalette.current
    var month by remember { mutableStateOf(YearMonth.from(selected)) }
    val today = LocalDate.now()
    val offset = month.atDay(1).dayOfWeek.value - 1
    val days = month.lengthOfMonth()
    val rows = (offset + days + 6) / 7
    val monthTaskCount = (1..days).sumOf { d -> tasks.count { it.occursOn(month.atDay(d)) } }

    Column(
        Modifier.fillMaxSize().gridBackground(p.grid).verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HudIconButton(R.drawable.ic_left, "Предыдущий месяц") { month = month.minusMonths(1) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatMonth(month).uppercase(), color = p.fg, fontFamily = Mono,
                    fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = 2.sp)
                HudCaption("$days ДНЕЙ · ${pad2(monthTaskCount)} ЗАДАЧ")
            }
            HudIconButton(R.drawable.ic_right, "Следующий месяц") { month = month.plusMonths(1) }
        }
        Spacer(Modifier.height(10.dp))

        key(month) {
        Column(Modifier.fillMaxWidth().border(1.5.dp, p.fg).background(p.panel).brackets(p.fg)) {
            // заголовок: номер недели + дни недели
            Row(Modifier.fillMaxWidth().background(p.fg).padding(vertical = 4.dp)) {
                Text("W", Modifier.width(26.dp), color = p.bg, fontFamily = Mono,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС").forEach {
                    Text(it, Modifier.weight(1f), color = p.bg, fontFamily = Mono,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
            for (r in 0 until rows) {
                val rowStart = month.atDay(1).minusDays(offset.toLong()).plusDays(r * 7L)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(pad2(weekOf(rowStart)), Modifier.width(26.dp), color = p.dim,
                        fontFamily = Mono, fontSize = 9.sp, textAlign = TextAlign.Center)
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - offset + 1
                        Box(Modifier.weight(1f).aspectRatio(0.8f).border(0.5.dp, p.line)) {
                            if (dayNum in 1..days) {
                                val d = month.atDay(dayNum)
                                Appear(r * 7 + c, stepMs = 12L) {
                                    DayCell(
                                        d = d,
                                        dayTasks = tasks.filter { it.occursOn(d) },
                                        done = done,
                                        isSelected = d == selected,
                                        isToday = d == today,
                                        onClick = { onPick(d) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        }
        Spacer(Modifier.height(12.dp))
        HudCaption("// ЛЕГЕНДА")
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp).background(p.fg)); HudCaption("ВЫБРАН", color = p.fg)
            Box(Modifier.size(14.dp).border(1.dp, p.line).hatch(p.dim)); HudCaption("ВСЁ ГОТОВО", color = p.fg)
            Box(Modifier.size(14.dp).brackets(p.fg, 5.dp, 2.dp)); HudCaption("СЕГОДНЯ", color = p.fg)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Category.values().forEach { HudTag(it.label, it.color) }
        }
    }
}

@Composable
private fun DayCell(
    d: LocalDate,
    dayTasks: List<Task>,
    done: Set<String>,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val allDone = dayTasks.isNotEmpty() && dayTasks.all { doneKey(it.id, d) in done }
    Column(
        Modifier.fillMaxSize()
            .hudClick(pressScale = 0.85f, haptic = true, onClick = onClick)
            .background(if (isSelected) p.fg else p.panel)
            .then(if (allDone && !isSelected) Modifier.hatch(p.dim) else Modifier)
            .then(if (isToday) Modifier.brackets(if (isSelected) p.bg else p.fg, 7.dp, 2.dp) else Modifier)
            .padding(4.dp)
    ) {
        Text(pad2(d.dayOfMonth), color = if (isSelected) p.bg else p.fg, fontFamily = Mono,
            fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        if (dayTasks.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                dayTasks.map { it.category }.distinct().take(3).forEach {
                    Box(Modifier.size(5.dp).background(it.color))
                }
            }
            Text("x${dayTasks.size}", color = if (isSelected) p.bg else p.dim,
                fontFamily = Mono, fontSize = 8.sp)
        }
    }
}
