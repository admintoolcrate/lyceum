package cc.toolcrate.lyceum.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Lyceum opens straight to the page; the cover is there for those who turn it on. */
class CoverDefaultTest {
    private fun store() = SettingsStore(
        PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } },
    )

    @Test fun offUntilChosen() = runBlocking {
        assertFalse(store().current().coverAtStart)
    }

    @Test fun keepsTheChoice() = runBlocking {
        val s = store()
        s.setCoverAtStart(true)
        assertTrue(s.current().coverAtStart)
    }
}
