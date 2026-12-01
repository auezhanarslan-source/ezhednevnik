package kz.arslan.planner

import android.content.Context
import org.json.JSONArray

/** Хранит задачи прямо в памяти телефона (SharedPreferences) */
object TaskStore {
    private const val PREFS = "planner"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(ctx: Context): List<Task> {
        val raw = prefs(ctx).getString("tasks", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { Task.fromJson(arr.getJSONObject(it)) }
    }

    fun save(ctx: Context, tasks: List<Task>) {
        val arr = JSONArray()
        tasks.forEach { arr.put(it.toJson()) }
        prefs(ctx).edit().putString("tasks", arr.toString()).apply()
    }

    fun loadDone(ctx: Context): Set<String> =
        prefs(ctx).getStringSet("done", emptySet())?.toSet() ?: emptySet()

    fun saveDone(ctx: Context, done: Set<String>) {
        prefs(ctx).edit().putStringSet("done", HashSet(done)).apply()
    }

    fun nextId(ctx: Context): Int {
        val p = prefs(ctx)
        val id = p.getInt("next_id", 1)
        p.edit().putInt("next_id", id + 1).apply()
        return id
    }

    fun isDark(ctx: Context): Boolean = prefs(ctx).getBoolean("dark", true)

    fun setDark(ctx: Context, dark: Boolean) {
        prefs(ctx).edit().putBoolean("dark", dark).apply()
    }

    fun isOnboarded(ctx: Context): Boolean = prefs(ctx).getBoolean("onboarded", false)

    fun setOnboarded(ctx: Context) {
        prefs(ctx).edit().putBoolean("onboarded", true).apply()
    }
}
