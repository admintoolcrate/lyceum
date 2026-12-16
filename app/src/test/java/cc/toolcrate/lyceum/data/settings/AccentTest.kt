package cc.toolcrate.lyceum.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import cc.toolcrate.lyceum.ui.theme.Accent
import cc.toolcrate.lyceum.ui.theme.paper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** The accent theme (docs/family-look.md, "Accent themes"): Lyceum's home accent, Sage, until chosen; kept once chosen. */
class AccentTest {
    private fun store() = SettingsStore(
        PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } },
    )

    @Test fun sageUntilChosen() = runBlocking {
        assertEquals(Accent.Sage, store().current().accent)
    }

    @Test fun keepsTheChoice() = runBlocking {
        val s = store()
        s.setAccent(Accent.Mono)
        assertEquals(Accent.Mono, s.current().accent)
    }

    @Test fun unknownNameIsTheHomeAccent() {
        assertEquals(Accent.Sage, Accent.of("Cloth"))
        assertEquals(Accent.Sage, Accent.of(null))
    }

    @Test fun monoIsTheInk() {
        assertEquals(paper(false).ink, paper(false, Accent.Mono).accent)
        assertEquals(paper(true).ink, paper(true, Accent.Mono).accent)
    }

    @Test fun textOnTheAccentIsThePage() {
        Accent.entries.forEach { a ->
            assertEquals(paper(false).page, paper(false, a).onAccent)
            assertEquals(paper(true).page, paper(true, a).onAccent)
        }
    }
}
