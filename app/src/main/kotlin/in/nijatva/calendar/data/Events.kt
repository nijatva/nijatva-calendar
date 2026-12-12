package `in`.nijatva.calendar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object Events {

    private const val FILE = "events"
    private const val KEY = "list"

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun load(context: Context): List<Event> {
        val raw = prefs(context).getString(KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(
                        Event(
                            id = o.getLong("id"),
                            title = o.optString("title", ""),
                            day = o.optLong("day", 0L),
                            startMinute = o.optInt("startMinute", 540),
                            durationMinutes = o.optInt("durationMinutes", 60),
                            note = o.optString("note", ""),
                        )
                    )
                }
            }.filter { it.title.isNotBlank() }.sortedWith(compareBy({ it.day }, { it.startMinute }))
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(context: Context, list: List<Event>) {
        val array = JSONArray()
        list.forEach { e ->
            array.put(
                JSONObject()
                    .put("id", e.id)
                    .put("title", e.title)
                    .put("day", e.day)
                    .put("startMinute", e.startMinute)
                    .put("durationMinutes", e.durationMinutes)
                    .put("note", e.note)
            )
        }
        prefs(context).edit().putString(KEY, array.toString()).apply()
    }

    fun add(context: Context, event: Event) = save(context, load(context) + event)

    fun remove(context: Context, id: Long) = save(context, load(context).filterNot { it.id == id })

    fun on(context: Context, day: Long): List<Event> =
        load(context).filter { sameDay(it.day, day) }.sortedBy { it.startMinute }

    fun sameDay(a: Long, b: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = a }
        val cb = Calendar.getInstance().apply { timeInMillis = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    /** Midnight of the first of the month containing [millis]. */
    fun monthStart(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun daysInMonth(millis: Long): Int = Calendar.getInstance().apply {
        timeInMillis = monthStart(millis)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)

    /** 1 = Monday .. 7 = Sunday, for the first day of the month. */
    fun firstWeekday(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = monthStart(millis) }
        val dow = cal.get(Calendar.DAY_OF_WEEK)          // 1 = Sunday
        return if (dow == Calendar.SUNDAY) 7 else dow - 1
    }

    fun dayOfMonth(millis: Long, offset: Int): Long = Calendar.getInstance().apply {
        timeInMillis = monthStart(millis)
        add(Calendar.DAY_OF_MONTH, offset)
    }.timeInMillis
}
