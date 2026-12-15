package cc.toolcrate.lyceum.backup

import cc.toolcrate.lyceum.TestClock
import cc.toolcrate.lyceum.data.DbTest
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.repo.PromptRepository
import cc.toolcrate.lyceum.domain.Entry
import cc.toolcrate.lyceum.domain.GoalRef
import cc.toolcrate.lyceum.domain.Mood
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes

/**
 * What the Drive backup does, minus the network: the whole journal exported, sealed with the
 * passphrase, opened on a new phone and merged in. And the same with twenty years of pages, so a
 * long-kept journal still exports, restores and searches.
 */
@RunWith(RobolectricTestRunner::class)
class BackupRoundTripTest : DbTest() {
    private val clock = TestClock()
    private val pass = "correct horse battery".toCharArray()

    private fun page(day: LocalDate, i: Int) = Entry(
        date = day, prompt = "What did you notice today?",
        body = "Day $i. A walk by the river, then work. " + "Some more words about the day. ".repeat(i % 7 + 1),
        mood = Mood.entries[i % Mood.entries.size], learned = if (i % 3 == 0) "Lesson $i" else null,
        tags = listOf("walk", "tag${i % 40}").take(i % 3), goal = if (i % 50 == 0) GoalRef("g$i", "Goal $i") else null,
    )

    @Test
    fun aSealedBackupRestoresEverythingOnANewPhone() = runTest {
        val entries = EntryRepository(db, clock)
        val prompts = PromptRepository(db)
        prompts.ensureSeeded()
        prompts.add("My own question?")
        (0 until 30).forEach { entries.save(page(LocalDate.of(2026, 1, 1).plusDays(it.toLong()), it)) }
        val before = entries.all()

        val sealed = Envelope.seal(JournalPorter(entries, prompts, clock).exportJson(), Envelope.deriveKey(pass.copyOf()))
        assertTrue("The sealed file must not contain the words", "river" !in sealed)

        db.clearAllTables()
        prompts.ensureSeeded()
        val restored = Envelope.open(Envelope.read(sealed), pass.copyOf())
        JournalPorter(entries, prompts, clock).importJson(restored)

        assertEquals(before, entries.all())
        assertTrue(prompts.observeAll().first().any { it.text == "My own question?" })
    }

    @Test
    fun twentyYearsOfPagesExportRestoreAndSearch() = runTest(timeout = 5.minutes) {
        val entries = EntryRepository(db, clock)
        val prompts = PromptRepository(db)
        val first = LocalDate.of(2006, 1, 1)
        val pages = (0 until 7305).map { page(first.plusDays(it.toLong()), it) }
        val started = System.nanoTime()
        entries.putAll(pages)
        val file = JournalPorter(entries, prompts, clock).exportJson()

        db.clearAllTables()
        val summary = JournalPorter(entries, prompts, clock).importJson(file)
        assertEquals(7305, summary.added)
        assertEquals(7305, entries.all().size)
        assertEquals(7305, entries.search("river", null).first().size)
        assertEquals(LocalDate.of(2010, 6, 1), entries.get(LocalDate.of(2010, 6, 1))?.date)
        val seconds = (System.nanoTime() - started) / 1e9
        println("Twenty years: stored, exported, restored and searched in %.1f s; export is %d KB".format(seconds, file.length / 1024))
    }
}
