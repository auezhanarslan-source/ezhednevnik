package kz.arslan.planner

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TaskEditor(
    initial: Task?,
    defaultDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    val context = LocalContext.current
    val p = LocalPalette.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: defaultDate) }
    var time by remember {
        mutableStateOf(initial?.time ?: LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0))
    }
    var rep by remember { mutableStateOf(initial?.repeat ?: Repeat.NONE) }
    var remind by remember { mutableStateOf(initial?.remind ?: true) }
    var category by remember { mutableStateOf(initial?.category ?: Category.OTHER) }

    // системные окна выбора даты/времени — в цвет темы
    val pickerTheme = if (p.dark) android.R.style.Theme_DeviceDefault_Dialog
    else android.R.style.Theme_DeviceDefault_Light_Dialog

    HudDialog(
        title = if (initial == null) "> НОВАЯ_ЗАДАЧА" else "> РЕДАКТОР",
        confirmText = "СОХРАНИТЬ",
        confirmEnabled = title.isNotBlank(),
        onConfirm = {
            onSave(
                Task(
                    id = initial?.id ?: TaskStore.nextId(context),
                    title = title.trim(),
                    date = date, time = time, repeat = rep,
                    remind = remind, category = category
                )
            )
        },
        onDismiss = onDismiss
    ) {
        HudCaption("ЧТО НУЖНО СДЕЛАТЬ")
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            singleLine = true,
            shape = RectangleShape,
            textStyle = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, color = p.fg),
            placeholder = { Text("например: SAT, 2 теста", fontFamily = Mono, color = p.dim) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = p.fg, unfocusedBorderColor = p.line,
                focusedTextColor = p.fg, unfocusedTextColor = p.fg, cursorColor = p.fg
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        HudCaption("КОГДА")
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoBox("ДАТА", formatNum(date), Modifier.weight(1f)) {
                DatePickerDialog(
                    context, pickerTheme,
                    { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                    date.year, date.monthValue - 1, date.dayOfMonth
                ).show()
            }
            InfoBox("ВРЕМЯ", time.toString(), Modifier.weight(1f)) {
                TimePickerDialog(
                    context, pickerTheme,
                    { _, h, min -> time = LocalTime.of(h, min) },
                    time.hour, time.minute, true
                ).show()
            }
        }

        Spacer(Modifier.height(12.dp))
        HudCaption("КАТЕГОРИЯ")
        Spacer(Modifier.height(4.dp))
        Category.values().toList().chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { cat ->
                    Segment(cat.label, cat == category, cat.color, Modifier.weight(1f)) { category = cat }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        Spacer(Modifier.height(6.dp))
        HudCaption("ПОВТОР")
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Repeat.values().forEach { r ->
                Segment(r.short, r == rep, null, Modifier.weight(1f)) { rep = r }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().hudClick(pressScale = 0.97f, haptic = true) { remind = !remind }
                .border(1.dp, p.line).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("НАПОМИНАНИЕ", color = p.fg, fontFamily = Mono, fontWeight = FontWeight.Bold)
                HudCaption(if (remind) "уведомление придёт вовремя" else "без уведомления")
            }
            HudTag(if (remind) " ВКЛ " else "ВЫКЛ", filled = remind)
        }
    }
}

/** Поле-кнопка: подпись + крупное значение */
@Composable
private fun InfoBox(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(modifier.hudClick(pressScale = 0.94f, onClick = onClick).border(1.5.dp, p.fg).padding(8.dp)) {
        HudCaption(label)
        Text(value, color = p.fg, fontFamily = Mono, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
    }
}

/** Сегмент выбора: выбранный залит цветом */
@Composable
private fun Segment(text: String, selected: Boolean, color: Color?, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    val c = color ?: p.fg
    val textTarget = when {
        !selected -> c
        color == null -> p.bg
        else -> Color.Black
    }
    val bg by animateColorAsState(if (selected) c else Color.Transparent, tween(220), label = "segBg")
    val textColor by animateColorAsState(textTarget, tween(220), label = "segText")
    Box(
        modifier.hudClick(pressScale = 0.9f, haptic = true, onClick = onClick)
            .border(1.5.dp, c)
            .background(bg)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontFamily = Mono, fontWeight = FontWeight.Bold,
            fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}
