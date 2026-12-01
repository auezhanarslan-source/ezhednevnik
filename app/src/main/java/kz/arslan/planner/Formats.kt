package kz.arslan.planner

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

val RU: Locale = Locale("ru")
private val monthGenFmt = DateTimeFormatter.ofPattern("MMMM", RU)   // «декабря»
private val monthFmt = DateTimeFormatter.ofPattern("LLLL yyyy", RU) // «декабрь 2026»
private val numFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")

fun formatNum(d: LocalDate): String = d.format(numFmt)
fun monthGenitive(d: LocalDate): String = d.format(monthGenFmt)
fun formatMonth(m: YearMonth): String = m.format(monthFmt)
fun weekOf(d: LocalDate): Int = d.get(WeekFields.ISO.weekOfWeekBasedYear())

fun dayTitle(d: LocalDate): String {
    val today = LocalDate.now()
    return when (d) {
        today -> "Сегодня"
        today.plusDays(1) -> "Завтра"
        today.minusDays(1) -> "Вчера"
        else -> d.dayOfWeek.getDisplayName(TextStyle.FULL, RU)
    }
}
