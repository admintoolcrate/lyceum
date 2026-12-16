package cc.toolcrate.lyceum.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WeekReviewTest {
    private val week = WeekRange.of(LocalDate.of(2026, 11, 16))
    private fun e(day: Int, learned: String? = null, mood: Mood? = null, tags: List<String> = emptyList()) =
        Entry(date = LocalDate.of(2026, 11, day), prompt = "", body = "b$day", learned = learned, mood = mood, tags = tags)

    @Test
    fun gathersOnlyTheWeekInOrder() {
        val review = WeekReview.of(week, listOf(e(20), e(15), e(16), e(23)))
        assertEquals(listOf(16, 20), review.entries.map { it.date.dayOfMonth })
    }

    @Test
    fun collectsLearnedLinesMoodsAndTags() {
        val review = WeekReview.of(
            week,
            listOf(
                e(18, learned = "Rest helps", mood = Mood.Even, tags = listOf("work", "sleep")),
                e(16, learned = " ", mood = Mood.Low, tags = listOf("work")),
                e(17, tags = listOf("Family")),
            ),
        )
        assertEquals(listOf(LocalDate.of(2026, 11, 18) to "Rest helps"), review.learned)
        assertEquals(listOf(Mood.Low, Mood.Even), review.moods.map { it.second })
        assertEquals(listOf("work", "Family", "sleep"), review.tags)
    }

    @Test
    fun everyDayOfTheWeekInOrderWithOrWithoutAPage() {
        val pages = listOf(
            Entry(date = LocalDate.of(2026, 11, 17), prompt = "", body = "A long walk by the river before work, then rain."),
            Entry(date = LocalDate.of(2026, 11, 19), prompt = "", body = "Short."),
        )
        val days = WeekReview.of(week, pages).days
        assertEquals((16..22).toList(), days.map { it.date.dayOfMonth })
        val tue = days[1]
        assertEquals("A long walk by the river before work…", tue.opening)
        assertEquals(10, tue.words)
        assertEquals("Short.", days[3].opening)
        assertEquals(1, days[3].words)
        val mon = days[0]
        assertEquals(null, mon.entry)
        assertEquals(null, mon.opening)
        assertEquals(0, mon.words)
    }

    @Test
    fun aPageWithOnlyALearnedLineOpensWithIt() {
        val page = Entry(date = LocalDate.of(2026, 11, 18), prompt = "", body = " ", learned = "Rest helps")
        val wed = WeekReview.of(week, listOf(page)).days[2]
        assertEquals("Rest helps", wed.opening)
        assertEquals(0, wed.words)
    }

    @Test
    fun openingKeepsWordsOnOneLine() {
        assertEquals("one two three", WeekReview.opening(" one\ntwo   three "))
        assertEquals("a b…", WeekReview.opening("a b c", max = 2))
        assertEquals("", WeekReview.opening("   "))
    }
}
