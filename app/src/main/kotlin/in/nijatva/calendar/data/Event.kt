package `in`.nijatva.calendar.data

/**
 * One event. `day` is the local date at midnight in millis, `startMinute` is minutes from
 * midnight — a calendar does not need timezones to show "3pm on the 12th".
 */
data class Event(
    val id: Long,
    val title: String,
    val day: Long,
    val startMinute: Int,
    val durationMinutes: Int = 60,
    val note: String = "",
) {
    fun time(): String = "%02d:%02d".format(startMinute / 60, startMinute % 60)
}
