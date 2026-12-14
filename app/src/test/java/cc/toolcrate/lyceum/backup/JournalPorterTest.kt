package cc.toolcrate.lyceum.backup

import cc.toolcrate.lyceum.TestClock
import cc.toolcrate.lyceum.data.DbTest
import cc.toolcrate.lyceum.data.db.SeedPrompts
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.repo.PromptRepository
import cc.toolcrate.lyceum.domain.Entry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class JournalPorterTest : DbTest() {
    private val clock = TestClock()

    @Test
    fun exportThenImportIntoAnEmptyJournalRestoresEverything() = runTest {
        val entries = EntryRepository(db, clock)
        val prompts = PromptRepository(db)
        prompts.ensureSeeded()
        prompts.add("My own?")
        entries.save(Entry(date = LocalDate.of(2026, 3, 1), prompt = "p", body = "One", tags = listOf("t")))
        entries.save(Entry(date = LocalDate.of(2026, 3, 2), prompt = "p", body = "Two"))
        val file = JournalPorter(entries, prompts, clock).exportJson()

        // A fresh phone.
        db.clearAllTables()
        prompts.ensureSeeded()
        val summary = JournalPorter(entries, prompts, clock).importJson(file)

        assertEquals(2, summary.added)
        assertEquals(listOf("One", "Two"), entries.all().map { it.body })
        assertEquals(listOf("t"), entries.all().first().tags)
        assertEquals(SeedPrompts.all + "My own?", prompts.observeAll().first().map { it.text })
    }

    @Test
    fun importingTheSameFileTwiceChangesNothing() = runTest {
        val entries = EntryRepository(db, clock)
        val prompts = PromptRepository(db)
        entries.save(Entry(date = LocalDate.of(2026, 3, 1), prompt = "p", body = "One"))
        val porter = JournalPorter(entries, prompts, clock)
        val file = porter.exportJson()
        val summary = porter.importJson(file)
        assertEquals(ImportSummary(0, 0, 1), summary)
        assertEquals("Everything in the file was already here.", summary.message)
    }

    @Test
    fun aRoundTripKeepsEveryFieldExactly() = runTest {
        val entries = EntryRepository(db, clock)
        val prompts = PromptRepository(db)
        val pages = listOf(
            Entry(
                date = LocalDate.of(2024, 2, 29), prompt = "What went well?",
                body = "Line one\n\n  Indented, with \"quotes\", ünïcödé, emoji 🌿 and a tab\tend.",
                mood = cc.toolcrate.lyceum.domain.Mood.Heavy, learned = "Rest is work too",
                tags = listOf("Ärger", "walk"), goal = cc.toolcrate.lyceum.domain.GoalRef("g-1", "Sleep earlier"),
            ),
            Entry(date = LocalDate.of(1999, 12, 31), prompt = "", body = "", learned = "Only a line"),
        )
        pages.forEach { entries.save(it) }
        val before = entries.all()
        val file = JournalPorter(entries, prompts, clock).exportJson()

        db.clearAllTables()
        JournalPorter(entries, prompts, clock).importJson(file)
        assertEquals(before, entries.all())
    }

    @Test
    fun aFileThatIsntAnExportChangesNothing() = runTest {
        val entries = EntryRepository(db, clock)
        val prompts = PromptRepository(db)
        entries.save(Entry(date = LocalDate.of(2026, 3, 1), prompt = "p", body = "Mine"))
        val before = entries.all()
        for (text in listOf("", "{", "[]", "{\"format\":\"other\"}", "{\"format\":\"lyceum\",\"version\":99}")) {
            try {
                JournalPorter(entries, prompts, clock).importJson(text)
                fail("Imported: $text")
            } catch (expected: JournalCodec.ImportException) {
            }
        }
        assertEquals(before, entries.all())
    }

    @Test
    fun aHugeFileIsRefusedBeforeItIsReadWhole() {
        val big = java.io.ByteArrayInputStream(ByteArray(2048) { 'a'.code.toByte() })
        try {
            DocumentIo.readLimited(big, maxBytes = 1024)
            fail("Read a file over the limit")
        } catch (e: JournalCodec.ImportException) {
            assertEquals("This file is too large to be a Lyceum export.", e.message)
        }
        assertEquals("small", DocumentIo.readLimited("small".byteInputStream(), maxBytes = 1024))
    }
}
