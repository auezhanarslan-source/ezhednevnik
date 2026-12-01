package kz.arslan.planner

import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

/** Как часто повторяется задача */
enum class Repeat(val label: String, val short: String, val code: String) {
    NONE("один раз", "1 РАЗ", "1X"),
    DAILY("каждый день", "ДЕНЬ", "DAY"),
    WEEKLY("каждую неделю", "НЕДЕЛЯ", "WEEK")
}

/** Категория задачи: название, код для тега и цвет */
enum class Category(val label: String, val code: String, val color: Color) {
    STUDY("УЧЁБА", "EDU", Color(0xFF2E9BFF)),
    SPORT("СПОРТ", "SPT", Color(0xFFFF3B3B)),
    HOME("ДОМ", "HOM", Color(0xFFFFC400)),
    PERSONAL("ЛИЧНОЕ", "PSN", Color(0xFFC25CFF)),
    OTHER("ДРУГОЕ", "OTH", Color(0xFF00D68F))
}

data class Task(
    val id: Int,
    val title: String,
    val date: LocalDate,
    val time: LocalTime,
    val repeat: Repeat,
    val remind: Boolean,
    val category: Category = Category.OTHER
) {
    fun occursOn(day: LocalDate): Boolean = when (repeat) {
        Repeat.NONE -> day == date
        Repeat.DAILY -> !day.isBefore(date)
        Repeat.WEEKLY -> !day.isBefore(date) && day.dayOfWeek == date.dayOfWeek
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("date", date.toString())
        .put("time", time.toString())
        .put("repeat", repeat.name)
        .put("remind", remind)
        .put("category", category.name)

    companion object {
        fun fromJson(o: JSONObject) = Task(
            id = o.getInt("id"),
            title = o.getString("title"),
            date = LocalDate.parse(o.getString("date")),
            time = LocalTime.parse(o.getString("time")),
            repeat = Repeat.valueOf(o.getString("repeat")),
            remind = o.getBoolean("remind"),
            // старые задачи без категории получают «Другое»
            category = runCatching { Category.valueOf(o.optString("category", "OTHER")) }
                .getOrDefault(Category.OTHER)
        )
    }
}

fun doneKey(taskId: Int, day: LocalDate) = "$taskId|$day"
