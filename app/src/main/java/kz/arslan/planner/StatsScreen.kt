package kz.arslan.planner

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private fun countPeriod(tasks: List<Task>, done: Set<String>, from: LocalDate, to: LocalDate): Pair<Int, Int> {
    var total = 0
    var ok = 0
    var d = from
    while (!d.isAfter(to)) {
        tasks.forEach {
            if (it.occursOn(d)) {
                total++
                if (doneKey(it.id, d) in done) ok++
            }
        }
        d = d.plusDays(1)
    }
    return ok to total
}

private fun streak(tasks: List<Task>, done: Set<String>): Int {
    val today = LocalDate.now()
    var count = 0
    val todayTasks = tasks.filter { it.occursOn(today) }
    if (todayTasks.isNotEmpty() && todayTasks.all { doneKey(it.id, today) in done }) count++
    var d = today.minusDays(1)
    repeat(365) {
        val dt = tasks.filter { it.occursOn(d) }
        if (dt.isNotEmpty()) {
            if (dt.all { doneKey(it.id, d) in done }) count++ else return count
        }
        d = d.minusDays(1)
    }
    return count
}

@Composable
fun StatsScreen(tasks: List<Task>, done: Set<String>) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val s = streak(tasks, done)

    Column(
        Modifier.fillMaxSize().gridBackground(p.grid).verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- Серия ---
        Appear(0) {
        Column(Modifier.fillMaxWidth().background(p.fg).brackets(p.bg, 12.dp, 3.dp).padding(14.dp)) {
            HudCaption("СЕРИЯ БЕЗ ПРОПУСКОВ", color = p.bg)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(pad2(animatedInt(s)), color = p.bg, fontFamily = Mono, fontWeight = FontWeight.ExtraBold,
                    fontSize = 64.sp, lineHeight = 64.sp)
                Spacer(Modifier.width(10.dp))
                Text("ДНЕЙ\nПОДРЯД", color = p.bg, fontFamily = Mono,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 10.dp))
            }
            Box(Modifier.fillMaxWidth().height(6.dp).hatch(p.bg, 10.dp, 3.dp))
        }
        }

        // --- Эффективность ---
        Panel("// ЭФФЕКТИВНОСТЬ", 1) {
            EfficiencyRow("СЕГОДНЯ", countPeriod(tasks, done, today, today))
            EfficiencyRow("7 ДНЕЙ", countPeriod(tasks, done, today.minusDays(6), today))
            EfficiencyRow("30 ДНЕЙ", countPeriod(tasks, done, today.minusDays(29), today))
        }

        // --- Тепловая карта 30 дней ---
        Panel("// КАРТА АКТИВНОСТИ · 30 ДНЕЙ", 2) {
            for (r in 0 until 3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0 until 10) {
                        val d = today.minusDays((29 - (r * 10 + c)).toLong())
                        val (ok, total) = countPeriod(tasks, done, d, d)
                        val m = Modifier.weight(1f).aspectRatio(1f).border(1.dp, p.line)
                        if (total == 0) {
                            Box(m.hatch(p.line))
                        } else {
                            val ratio = ok.toFloat() / total
                            Box(m.background(p.fg.copy(alpha = 0.1f + 0.9f * ratio)))
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
            }
            Row {
                HudCaption("${formatNum(today.minusDays(29))}")
                Spacer(Modifier.weight(1f))
                HudCaption("СЕГОДНЯ >")
            }
        }

        // --- По категориям ---
        Panel("// КАТЕГОРИИ · 30 ДНЕЙ", 3) {
            Category.values().forEach { cat ->
                val (ok, total) = countPeriod(tasks.filter { it.category == cat }, done,
                    today.minusDays(29), today)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                    Text(cat.label, color = cat.color, fontFamily = Mono, fontWeight = FontWeight.Bold,
                        fontSize = 11.sp, modifier = Modifier.width(70.dp))
                    Bar(if (total == 0) 0f else ok.toFloat() / total, cat.color, Modifier.weight(1f))
                    Text(" ${pad2(ok)}/${pad2(total)}", color = p.fg, fontFamily = Mono, fontSize = 11.sp)
                }
            }
        }

        // --- Счётчики ---
        Appear(4) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Counter("ВСЕГО", tasks.size, Modifier.weight(1f))
            Counter("ПОВТОР", tasks.count { it.repeat != Repeat.NONE }, Modifier.weight(1f))
            Counter("ALRM", tasks.count { it.remind }, Modifier.weight(1f))
        }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Panel(title: String, index: Int, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Appear(index) {
        Column(Modifier.fillMaxWidth().border(1.5.dp, p.fg).background(p.panel).padding(12.dp)) {
            HudCaption(title, color = p.fg)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun EfficiencyRow(label: String, data: Pair<Int, Int>) {
    val p = LocalPalette.current
    val (ok, total) = data
    val part = if (total == 0) 0f else ok.toFloat() / total
    val shownPercent = animatedInt((part * 100).toInt())
    Column(Modifier.padding(vertical = 4.dp)) {
        Row {
            HudCaption(label, color = p.fg)
            Spacer(Modifier.weight(1f))
            Text(if (total == 0) "—" else "$shownPercent% · $ok/$total",
                color = p.fg, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
        Spacer(Modifier.height(4.dp))
        // 20 блоков
        val filled = shownPercent / 5
        Row(Modifier.fillMaxWidth().height(10.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(20) { i ->
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(if (i < filled) p.fg else p.line.copy(alpha = 0.4f)))
            }
        }
    }
}

@Composable
private fun Bar(part: Float, color: Color, modifier: Modifier) {
    val p = LocalPalette.current
    val f by animateFloatAsState(part, tween(600), label = "catBar")
    Box(modifier.height(10.dp).border(1.dp, p.line)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(color))
    }
}

@Composable
private fun Counter(label: String, value: Int, modifier: Modifier) {
    val p = LocalPalette.current
    Column(modifier.border(1.dp, p.fg).background(p.panel).padding(10.dp)) {
        Text(pad2(animatedInt(value)), color = p.fg, fontFamily = Mono, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
        HudCaption(label)
    }
}
