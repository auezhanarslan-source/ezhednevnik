package kz.arslan.planner

import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(dark: Boolean, onToggleTheme: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalPalette.current

    // проверяем разрешения каждый раз, когда возвращаемся из системных настроек
    var refresh by remember { mutableStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val notifOk = remember(refresh) { Permissions.notificationsOk(ctx) }
    val batteryOk = remember(refresh) { Permissions.batteryOk(ctx) }
    val exactOk = remember(refresh) { Permissions.exactAlarmsOk(ctx) }

    var testSent by remember { mutableStateOf(false) }
    LaunchedEffect(testSent) {
        if (testSent) {
            delay(12_000)
            testSent = false
        }
    }

    Column(
        Modifier.fillMaxSize().gridBackground(p.grid).verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Section("// ВНЕШНИЙ ВИД", 0) {
            SettingRow("ТЕМА", if (dark) "[ НОЧЬ ]" else "[ ДЕНЬ ]", onClick = onToggleTheme)
        }

        Section("// УВЕДОМЛЕНИЯ · ДИАГНОСТИКА", 1) {
            StatusRow("УВЕДОМЛЕНИЯ", notifOk) { Permissions.openNotifications(ctx) }
            StatusRow("РАБОТА В ФОНЕ", batteryOk) { Permissions.openBattery(ctx) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                StatusRow("ТОЧНОЕ ВРЕМЯ", exactOk) { Permissions.openExactAlarms(ctx) }
            }
            if (Permissions.isXiaomi()) {
                StatusRow("АВТОЗАПУСК", null) { Permissions.openAutostart(ctx) }
                Spacer(Modifier.height(4.dp))
                HudCaption("XIAOMI/POCO: включи автозапуск, иначе напоминания могут опаздывать")
            }
            Spacer(Modifier.height(10.dp))
            HudTextButton(
                if (testSent) "ЖДИ 10 СЕКУНД..." else "ТЕСТ: УВЕДОМЛЕНИЕ ЧЕРЕЗ 10 С",
                inverted = !testSent,
                enabled = !testSent
            ) {
                ReminderScheduler.scheduleTest(ctx)
                testSent = true
            }
            Spacer(Modifier.height(4.dp))
            HudCaption("нажми и сверни приложение — уведомление должно прийти")
        }

        Section("// ИИ-АССИСТЕНТ", 2) {
            HudCaption("ключ API и язык — на этапе 2", color = p.fg)
        }

        Section("// О ПРИЛОЖЕНИИ", 3) {
            Text("ЕЖЕДНЕВНИК v3.0", color = p.fg, fontFamily = Mono, fontWeight = FontWeight.ExtraBold)
            HudCaption("${Build.MANUFACTURER} ${Build.MODEL} · ANDROID ${Build.VERSION.RELEASE}")
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Section(title: String, index: Int, content: @Composable () -> Unit) {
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
private fun SettingRow(label: String, value: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().hudClick(pressScale = 0.97f, haptic = true, onClick = onClick)
            .border(1.dp, p.line).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = p.fg, fontFamily = Mono, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f))
        Text(value, color = p.fg, fontFamily = Mono, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
    }
}

/** Строка проверки: [OK] — всё хорошо, [!!] — нужно исправить, нажатие открывает настройки */
@Composable
private fun StatusRow(label: String, ok: Boolean?, onFix: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .hudClick(pressScale = 0.97f, onClick = onFix)
            .border(1.dp, if (ok == false) p.fg else p.line)
            .then(if (ok == false) Modifier.hatch(p.line) else Modifier)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = p.fg, fontFamily = Mono, fontWeight = FontWeight.Bold,
            fontSize = 13.sp, modifier = Modifier.weight(1f))
        when (ok) {
            true -> HudTag(" OK ", filled = true)
            false -> HudTag("ИСПРАВИТЬ")
            null -> HudTag("ОТКРЫТЬ")
        }
    }
}
