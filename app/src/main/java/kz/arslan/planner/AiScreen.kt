package kz.arslan.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Вкладка ИИ-ассистента. Сам ассистент появится на этапе 2 */
@Composable
fun AiScreen() {
    val p = LocalPalette.current
    val lines = listOf(
        "> инициализация голосового модуля... OK",
        "> языки распознавания: РУ / ҚАЗ / EN",
        "> локальный разборщик фраз... ОЖИДАНИЕ",
        "> подключение к Claude Haiku... НЕТ КЛЮЧА",
        "> статус: модуль будет установлен в версии 4.0"
    )
    Column(
        Modifier.fillMaxSize().gridBackground(p.grid).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Appear(0) {
            Column(Modifier.fillMaxWidth().background(p.fg).brackets(p.bg, 12.dp, 3.dp).padding(14.dp)) {
                HudCaption("МОДУЛЬ", color = p.bg)
                Text("ИИ-АССИСТЕНТ", color = p.bg, fontFamily = Mono,
                    fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                HudCaption("ЭТАП 2 · В РАЗРАБОТКЕ", color = p.bg)
            }
        }
        Appear(1) {
            Column(Modifier.fillMaxWidth().border(1.5.dp, p.fg).background(p.panel).padding(12.dp)) {
                HudCaption("// ЖУРНАЛ СИСТЕМЫ", color = p.fg)
                Spacer(Modifier.height(8.dp))
                lines.forEachIndexed { i, line ->
                    TypewriterText(line, color = p.fg, startDelay = 300L + i * 900L, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("> ", color = p.fg, fontFamily = Mono)
                    BlinkingCursor()
                }
            }
        }
        Appear(2) {
            Column(Modifier.fillMaxWidth().border(1.dp, p.line).background(p.panel).padding(12.dp)) {
                HudCaption("// ЧТО БУДЕТ УМЕТЬ")
                Spacer(Modifier.height(6.dp))
                listOf(
                    "создавать задачи голосом",
                    "переспрашивать дату и время",
                    "понимать казахский и английский",
                    "отвечать голосом"
                ).forEach {
                    Text("· $it", color = p.fg, fontFamily = Mono, fontSize = 12.sp)
                }
            }
        }
    }
}
