package `in`.nijatva.calendar

import `in`.nijatva.calendar.data.Event
import `in`.nijatva.calendar.data.Events
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/** The month grid is arithmetic, and arithmetic is where a calendar goes wrong quietly. */
class CalendarTest {

    private fun millis(year: Int, month: Int, day: Int): Long = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
    }.timeInMillis

    @Test
    fun `march 2025 has 31 days`() = assertEquals(31, Events.daysInMonth(millis(2025, Calendar.MARCH, 15)))

    @Test
    fun `february 2024 has 29 days`() = assertEquals(29, Events.daysInMonth(millis(2024, Calendar.FEBRUARY, 10)))

    @Test
    fun `february 2025 has 28 days`() = assertEquals(28, Events.daysInMonth(millis(2025, Calendar.FEBRUARY, 10)))

    @Test
    fun `march 2025 starts on a saturday, which is column 6`() =
        assertEquals(6, Events.firstWeekday(millis(2025, Calendar.MARCH, 1)))

    @Test
    fun `a month start is midnight on the first`() {
        val start = Events.monthStart(millis(2025, Calendar.MARCH, 15))
        val cal = Calendar.getInstance().apply { timeInMillis = start }
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
    }

    @Test
    fun `two moments on the same day are the same day`() {
        val morning = Calendar.getInstance().apply {
            timeInMillis = millis(2025, Calendar.MARCH, 12)
            set(Calendar.HOUR_OF_DAY, 6)
        }.timeInMillis
        val evening = Calendar.getInstance().apply {
            timeInMillis = millis(2025, Calendar.MARCH, 12)
            set(Calendar.HOUR_OF_DAY, 22)
        }.timeInMillis
        assertTrue(Events.sameDay(morning, evening))
    }

    @Test
    fun `the same time on different days is not the same day`() {
        assertTrue(!Events.sameDay(millis(2025, Calendar.MARCH, 12), millis(2025, Calendar.MARCH, 13)))
    }

    @Test
    fun `an event shows its time with two digits`() {
        assertEquals("09:05", Event(id = 1, title = "x", day = 0, startMinute = 9 * 60 + 5).time())
        assertEquals("23:59", Event(id = 1, title = "x", day = 0, startMinute = 23 * 60 + 59).time())
    }
}
