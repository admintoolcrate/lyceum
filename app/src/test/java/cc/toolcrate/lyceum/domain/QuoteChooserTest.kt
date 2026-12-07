package cc.toolcrate.lyceum.domain

import cc.toolcrate.lyceum.quotes.Quotes
import cc.toolcrate.lyceum.quotes.Theme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class QuoteChooserTest {
    private val day = LocalDate.of(2026, 4, 2)
    private fun entry(body: String = "An ordinary day.", mood: Mood? = null, learned: String? = null) =
        Entry(date = day, prompt = "", body = body, mood = mood, learned = learned)

    @Test
    fun heavyDaysGetEndurance() {
        assertEquals(Theme.Endurance, QuoteChooser.themeFor(entry(mood = Mood.Heavy, body = "I enjoyed lunch")))
        assertEquals(Theme.Endurance, QuoteChooser.themeFor(entry(mood = Mood.Low)))
    }

    @Test
    fun wordsInThePageChooseTheTheme() {
        assertEquals(Theme.Balance, QuoteChooser.themeFor(entry(body = "I slipped on the diet")))
        assertEquals(Theme.Balance, QuoteChooser.themeFor(entry(body = "Ate too much at dinner")))
        assertEquals(Theme.Joy, QuoteChooser.themeFor(entry(body = "Laughed with my sister", mood = Mood.Even)))
        assertEquals(Theme.Choice, QuoteChooser.themeFor(entry(body = "I said no to the extra shift")))
    }

    @Test
    fun wholeWordsOnly() {
        // "hardware" must not count as "hard".
        assertEquals(Theme.Reflection, QuoteChooser.themeFor(entry(body = "Bought hardware")))
    }

    @Test
    fun fallbacksFollowLearnedThenMood() {
        assertEquals(Theme.Practice, QuoteChooser.themeFor(entry(learned = "Patience pays")))
        assertEquals(Theme.Joy, QuoteChooser.themeFor(entry(mood = Mood.Bright)))
        assertEquals(Theme.Reflection, QuoteChooser.themeFor(entry()))
    }

    @Test
    fun timeWithPeopleGetsFriendship() {
        assertEquals(Theme.Friendship, QuoteChooser.themeFor(entry(body = "Long walk with an old friend")))
        assertEquals(Theme.Friendship, QuoteChooser.themeFor(entry(body = "Dinner with my brother")))
        assertEquals(Theme.Habit, QuoteChooser.themeFor(entry(body = "Kept the morning routine")))
    }

    @Test
    fun passagesCarryTheirSourceAndSocratesIsCreditedToPlato() {
        val apology = Quotes.all.first { it.title == "Apology" && it.ref == "38a" }
        assertEquals("Socrates, in Plato's Apology 38a, tr. H. N. Fowler", apology.attribution)
        assertTrue(Quotes.all.none { it.author == "Socrates" })
        val ethics = Quotes.all.first { it.title == "Nicomachean Ethics" && it.ref == "II.1, 1103b" }
        assertEquals("Aristotle, Nicomachean Ethics II.1, 1103b, tr. H. Rackham", ethics.attribution)
    }

    @Test
    fun sameDaySameQuoteAndAlwaysFromTheTheme() {
        val e = entry(mood = Mood.Low)
        assertEquals(QuoteChooser.choose(e), QuoteChooser.choose(e))
        assertEquals(Theme.Endurance, QuoteChooser.choose(e).theme)
    }

    @Test
    fun everyThemeHasPassagesAndTheyAreShort() {
        Theme.entries.forEach { assertTrue("$it is empty", Quotes.ofTheme(it).isNotEmpty()) }
        Quotes.all.forEach { q ->
            assertTrue(q.citation, q.text.length <= 260)
            // Whole sentences: a capital first, a full stop (or the source's question mark) last.
            assertTrue(q.citation, q.text.first().isUpperCase() && q.text.last() in ".?!")
            assertTrue(q.citation, !q.text.startsWith("…") && !q.text.endsWith("…"))
        }
        assertEquals(Quotes.all.size, Quotes.all.map { it.text }.toSet().size)
    }
}
