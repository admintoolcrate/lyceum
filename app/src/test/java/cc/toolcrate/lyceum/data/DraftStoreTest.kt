package cc.toolcrate.lyceum.data

import cc.toolcrate.lyceum.data.drafts.Draft
import cc.toolcrate.lyceum.data.drafts.DraftStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate

class DraftStoreTest {
    @get:Rule val folder = TemporaryFolder()
    private val day = LocalDate.of(2026, 12, 15)

    @Test
    fun failedWritePreservesPreviousPageAndLaterEditsCanReplaceIt() = runBlocking {
        val store = DraftStore(folder.root)
        val previous = Draft("A thought", learned = "Rest", tags = listOf("home"))
        assertTrue(store.put(day, previous))
        folder.newFolder("$day.json.tmp")
        assertFalse(store.put(day, Draft("Interrupted")))
        assertEquals(previous, DraftStore(folder.root).get(day))
        val next = previous.copy(body = "A thought\n続き")
        assertTrue(store.put(day, next))
        assertEquals(next, store.get(day))
    }

    @Test
    fun failedReplacementDoesNotDeleteTheDestinationOrLeavePrivateText() = runBlocking {
        val store = DraftStore(folder.root)
        val destination = folder.newFolder("$day.json")
        assertFalse(store.put(day, Draft("Unfinished")))
        assertTrue(destination.isDirectory)
        assertFalse(folder.root.resolve("$day.json.tmp").exists())
    }

    @Test
    fun openingAndClearingRemoveOnlyThatDaysInterruptedWrite() = runBlocking {
        val store = DraftStore(folder.root)
        val other = folder.newFile("${day.plusDays(1)}.json.tmp")
        val page = Draft("Last complete version")
        assertTrue(store.put(day, page))
        val partial = folder.newFile("$day.json.tmp")
        partial.writeText("{")
        assertEquals(page, store.get(day))
        assertFalse(partial.exists())
        partial.writeText("interrupted")
        store.clear(day)
        assertFalse(partial.exists())
        assertFalse(folder.root.resolve("$day.json").exists())
        assertTrue(other.exists())
    }
}
