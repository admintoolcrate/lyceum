package cc.toolcrate.lyceum.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PlainTextTest {
    @Test
    fun everyPageInDateOrderWithItsNotes() {
        val text = PlainText.format(
            listOf(
                Entry(LocalDate.of(2026, 3, 11), "Who did you see?", "Nobody.\n"),
                Entry(
                    LocalDate.of(2026, 3, 10), "What went well?", "A walk.\n\nThen rain.", Mood.Good,
                    "Rest is work too", listOf("walk", "rain"), GoalRef("g1", "Sleep earlier"),
                ),
            ),
            exportedOn = LocalDate.of(2026, 3, 12),
        )
        assertEquals(
            """
            Lyceum journal
            Exported on Thursday, 12 March 2026. 2 pages.


            Tuesday, 10 March 2026
            ======================

            What went well?

            A walk.

            Then rain.

            Mood: Good
            One thing I learned: Rest is work too
            Tags: walk, rain
            Stagira goal: Sleep earlier


            Wednesday, 11 March 2026
            ========================

            Who did you see?

            Nobody.

            """.trimIndent(),
            text,
        )
    }

    @Test
    fun anEmptyJournalSaysSo() {
        assertEquals("Lyceum journal\nExported on Thursday, 12 March 2026. 0 pages.\n", PlainText.format(emptyList(), LocalDate.of(2026, 3, 12)))
    }
}
