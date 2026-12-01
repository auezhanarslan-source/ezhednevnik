package kz.arslan.planner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.absoluteValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        applyBars(TaskStore.isDark(this))
        super.onCreate(savedInstanceState)
        Notifications.createChannel(this)
        // если в настройках телефона анимации выключены — уважаем это
        val motion = Settings.Global.getFloat(
            contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) > 0f
        setContent {
            var dark by remember { mutableStateOf(TaskStore.isDark(this)) }
            CompositionLocalProvider(LocalMotion provides motion) {
                PlannerTheme(dark) {
                    PlannerApp(
                        dark = dark,
                        onToggleTheme = {
                            dark = !dark
                            TaskStore.setDark(this, dark)
                            applyBars(dark)
                        }
                    )
                }
            }
        }
    }

    private fun applyBars(dark: Boolean) {
        val t = android.graphics.Color.TRANSPARENT
        val style = if (dark) SystemBarStyle.dark(t) else SystemBarStyle.light(t, t)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlannerApp(dark: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current
    val p = LocalPalette.current
    val tasks = remember { mutableStateListOf<Task>().apply { addAll(TaskStore.load(context)) } }
    var done by remember { mutableStateOf(TaskStore.loadDone(context)) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var editing by remember { mutableStateOf<Task?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Task?>(null) }
    var showOnboarding by remember {
        mutableStateOf(Permissions.isXiaomi() && !TaskStore.isOnboarded(context))
    }

    val pager = rememberPagerState(initialPage = 0) { 5 }
    val scope = rememberCoroutineScope()
    fun goTo(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        ReminderScheduler.rescheduleAll(context)
    }

    fun saveTask(t: Task) {
        val i = tasks.indexOfFirst { it.id == t.id }
        if (i >= 0) tasks[i] = t else tasks.add(t)
        TaskStore.save(context, tasks)
        ReminderScheduler.schedule(context, t)
    }

    fun deleteTask(t: Task) {
        tasks.removeAll { it.id == t.id }
        TaskStore.save(context, tasks)
        ReminderScheduler.cancel(context, t.id)
        done = done.filterNot { it.startsWith("${t.id}|") }.toSet()
        TaskStore.saveDone(context, done)
    }

    fun toggleDone(t: Task, day: LocalDate) {
        val key = doneKey(t.id, day)
        done = if (key in done) done - key else done + key
        TaskStore.saveDone(context, done)
    }

    Scaffold(
        containerColor = p.bg,
        topBar = { TopBar(dark = dark, onToggleTheme = onToggleTheme) },
        bottomBar = {
            BottomBar(
                position = pager.currentPage + pager.currentPageOffsetFraction,
                onTab = { goTo(it) }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = pager.currentPage == 0,
                enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = 400f)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                NewTaskButton { editing = null; showEditor = true }
            }
        }
    ) { padding ->
        HorizontalPager(
            state = pager,
            modifier = Modifier.padding(padding).fillMaxSize(),
            beyondBoundsPageCount = 1
        ) { page ->
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    // соседняя страница при свайпе слегка уменьшается и тускнеет
                    val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction)
                        .absoluteValue.coerceIn(0f, 1f)
                    alpha = 1f - 0.5f * offset
                    val s = 1f - 0.06f * offset
                    scaleX = s
                    scaleY = s
                }
            ) {
                when (page) {
                    0 -> DayScreen(
                        date = selectedDate,
                        onDateChange = { selectedDate = it },
                        tasks = tasks,
                        done = done,
                        onToggle = { toggleDone(it, selectedDate) },
                        onEdit = { editing = it; showEditor = true },
                        onDelete = { toDelete = it }
                    )
                    1 -> CalendarScreen(
                        selected = selectedDate,
                        tasks = tasks,
                        done = done,
                        onPick = { selectedDate = it; goTo(0) }
                    )
                    2 -> AiScreen()
                    3 -> StatsScreen(tasks = tasks, done = done)
                    else -> SettingsScreen(dark = dark, onToggleTheme = onToggleTheme)
                }
            }
        }
    }

    if (showEditor) {
        TaskEditor(
            initial = editing,
            defaultDate = selectedDate,
            onDismiss = { showEditor = false },
            onSave = { saveTask(it); showEditor = false }
        )
    }

    toDelete?.let { t ->
        HudDialog(
            title = "> УДАЛИТЬ?",
            confirmText = "УДАЛИТЬ",
            onConfirm = { deleteTask(t); toDelete = null },
            onDismiss = { toDelete = null }
        ) {
            HudCaption(
                if (t.repeat == Repeat.NONE) "задача будет удалена"
                else "задача удалится целиком, со всеми повторами",
                color = p.fg
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "«${t.title}»", color = p.fg, fontFamily = Mono,
                modifier = Modifier.border(1.dp, p.line).padding(8.dp)
            )
        }
    }

    // Первый запуск на Xiaomi/POCO: объясняем, зачем нужны настройки
    if (showOnboarding) {
        HudDialog(
            title = "> ВАЖНО",
            confirmText = "НАСТРОИТЬ",
            onConfirm = {
                TaskStore.setOnboarded(context)
                showOnboarding = false
                goTo(4)
            },
            onDismiss = {
                TaskStore.setOnboarded(context)
                showOnboarding = false
            }
        ) {
            HudCaption("обнаружен телефон Xiaomi / POCO", color = p.fg)
            Spacer(Modifier.height(8.dp))
            Text(
                "Оболочка этого телефона усыпляет приложения ради батареи, и напоминания могут " +
                    "опаздывать. В «Настройках» есть проверка: включи всё до статуса OK " +
                    "и сделай тестовое уведомление.",
                color = p.fg, fontFamily = Mono
            )
        }
    }
}
