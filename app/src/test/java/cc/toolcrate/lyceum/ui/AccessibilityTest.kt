package cc.toolcrate.lyceum.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import cc.toolcrate.lyceum.TestClock
import cc.toolcrate.lyceum.data.DbTest
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.settings.SettingsStore
import cc.toolcrate.lyceum.domain.Entry
import cc.toolcrate.lyceum.security.AppLock
import cc.toolcrate.lyceum.ui.journal.JournalScreen
import cc.toolcrate.lyceum.ui.journal.JournalViewModel
import cc.toolcrate.lyceum.ui.lock.LockScreen
import cc.toolcrate.lyceum.ui.settings.SettingSwitch
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import cc.toolcrate.lyceum.ui.theme.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** What TalkBack hears, and that the lock screen still works at 200 % text. */
@RunWith(RobolectricTestRunner::class)
class AccessibilityTest : DbTest() {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = TestClock(Instant.parse("2026-11-19T18:00:00Z"), ZoneOffset.UTC)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun theLockScreenCanBeUsedInLandscapeAtDoubleTextSize() {
        val store = SettingsStore(PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } })
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                LyceumTheme(ThemeMode.Light) { LockScreen(AppLock(store, clock), biometric = false) }
            }
        }
        compose.onNodeWithContentDescription("Enter").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("0").assertHasClickAction()
    }

    @Test
    fun calendarDaysSayWhetherThereIsAPage() {
        val entries = EntryRepository(db, clock)
        runBlocking { entries.save(Entry(LocalDate.of(2026, 11, 18), "p", "Written")) }
        compose.setContent {
            LyceumTheme(ThemeMode.Light) {
                JournalScreen(onOpen = {}, onWrite = {}, onOpenSettings = {}, viewModel = JournalViewModel(entries, clock))
            }
        }
        compose.waitUntil(5_000) {
            compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Wednesday 18 November, a page")))
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Wednesday 18 November, a page").assertHasClickAction()
        compose.onNodeWithContentDescription("Thursday 19 November, today").assertHasClickAction()
        assertTrue("The title and the month are headings", compose.onAllNodes(isHeading()).fetchSemanticsNodes().size >= 2)
    }

    @Test
    fun aSettingSwitchIsOneControl() {
        var on = false
        compose.setContent { LyceumTheme(ThemeMode.Light) { SettingSwitch("Cover on opening", "Shown for a moment", on, { on = it }) } }
        val switches = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)).fetchSemanticsNodes()
        assertEquals(1, switches.size)
    }
}
