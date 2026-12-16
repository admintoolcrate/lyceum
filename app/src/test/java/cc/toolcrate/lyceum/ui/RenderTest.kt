package cc.toolcrate.lyceum.ui

import cc.toolcrate.lyceum.widget.TodayWidgets
import androidx.test.core.app.ApplicationProvider
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.Modifier
import android.graphics.Canvas
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.robolectric.Shadows.shadowOf
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.SavedStateHandle
import cc.toolcrate.lyceum.TestClock
import cc.toolcrate.lyceum.data.DbTest
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.repo.PromptRepository
import cc.toolcrate.lyceum.domain.Entry
import cc.toolcrate.lyceum.domain.Mood
import cc.toolcrate.lyceum.stagira.PendingGoal
import cc.toolcrate.lyceum.ui.editor.EditorScreen
import cc.toolcrate.lyceum.ui.editor.EditorViewModel
import cc.toolcrate.lyceum.ui.journal.JournalScreen
import cc.toolcrate.lyceum.ui.journal.JournalViewModel
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import cc.toolcrate.lyceum.ui.theme.ThemeMode
import cc.toolcrate.lyceum.ui.week.WeekScreen
import cc.toolcrate.lyceum.ui.week.WeekViewModel
import kotlinx.coroutines.runBlocking
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import cc.toolcrate.lyceum.data.settings.SettingsStore
import cc.toolcrate.lyceum.domain.QuoteChooser
import cc.toolcrate.lyceum.security.AppLock
import cc.toolcrate.lyceum.ui.editor.QuoteContent
import cc.toolcrate.lyceum.ui.entry.EntryScreen
import cc.toolcrate.lyceum.ui.entry.EntryViewModel
import cc.toolcrate.lyceum.ui.lock.LockScreen
import cc.toolcrate.lyceum.ui.prompts.PromptsScreen
import cc.toolcrate.lyceum.ui.prompts.PromptsViewModel
import cc.toolcrate.lyceum.ui.search.SearchScreen
import cc.toolcrate.lyceum.ui.search.SearchViewModel
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import cc.toolcrate.lyceum.reminder.ReminderScheduler
import cc.toolcrate.lyceum.backup.JournalPorter
import cc.toolcrate.lyceum.backup.DocumentIo
import cc.toolcrate.lyceum.ui.settings.SettingsScreen
import cc.toolcrate.lyceum.ui.settings.SettingsViewModel
import cc.toolcrate.lyceum.ui.settings.AboutScreen
import androidx.compose.material3.Text
import androidx.compose.ui.test.performClick
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Draws real screens with sample pages, in both modes, to check the theme and fonts load.
 * Images land in app/build/screens/ for a person to look at; the test fails only if drawing fails.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class RenderTest : DbTest() {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = TestClock(Instant.parse("2026-11-19T18:00:00Z"), ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 19)

    private fun seed() = runBlocking {
        val prompts = PromptRepository(db).also { it.ensureSeeded() }
        val entries = EntryRepository(db, clock)
        val pages = listOf(
            Entry(today.minusDays(3), "What went well? What slipped? Why?", "A long walk by the river before work. Slipped on the evening: too much scrolling, too little sleep.", Mood.Even, "Walking first makes the day kinder", listOf("walk", "sleep")),
            Entry(today.minusDays(2), "What did you do today that took some courage?", "Said no to the extra project. It felt awkward for an hour, then like relief.", Mood.Good, null, listOf("work")),
            Entry(today.minusDays(1), "Who did you spend time with, and how did it feel?", "Dinner with my sister. We laughed about the old flat.", Mood.Bright, "Call her more often", listOf("family")),
        )
        pages.forEach { entries.save(it) }
        entries to prompts
    }

    /** Lets the main looper (where viewModelScope runs) and Room's threads work until [done]. */
    private fun pumpUntil(done: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000
        while (!done()) {
            check(System.currentTimeMillis() < deadline) { "Timed out waiting for the screen to load" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    private fun shoot(name: String, mode: ThemeMode, accent: cc.toolcrate.lyceum.ui.theme.Accent = cc.toolcrate.lyceum.ui.theme.Accent.Home, content: @Composable () -> Unit) {
        // The same approach as Stagira's screenshots: advance the clock by hand, then draw the window.
        compose.mainClock.autoAdvance = false
        compose.setContent {
            LyceumTheme(mode, accent) { Box(Modifier.fillMaxSize().background(LyceumTheme.paper.page)) { content() } }
        }
        // Flows start once the screen subscribes; give Room's threads a moment, frame by frame.
        repeat(30) {
            compose.mainClock.advanceTimeBy(100)
            // Also move the looper's own clock, so delays in view models (search's debounce) run.
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(100))
            Thread.sleep(20)
        }
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val dir = File("build/screens").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun todayLight() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock)
        pumpUntil { vm.state.value.loaded }
        shoot("today-light", ThemeMode.Light) { EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm) }
        compose.onNodeWithText("Lyceum").assertExists()
        // Today's prompt follows the date: 19 Nov 2026 is epoch day 20776, and 20776 mod 12 = 4.
        compose.onNodeWithText(cc.toolcrate.lyceum.data.db.SeedPrompts.all[4]).assertExists()
        compose.mainClock.autoAdvance = true
        compose.onNodeWithContentDescription("Thursday 19 November 2026").assertIsDisplayed()
        compose.onNodeWithContentDescription("0 words").assertIsDisplayed()
        val field = compose.onNodeWithContentDescription("The page")
        field.performTextInput("One")
        compose.onNodeWithContentDescription("1 word").assertExists()
        field.performTextInput(" more\nline")
        compose.onNodeWithContentDescription("3 words").assertExists()
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun todayNarrowWithDoubleText() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(
            SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()),
            cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock,
        )
        pumpUntil { vm.state.value.loaded }
        shoot("today-narrow", ThemeMode.Light) {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm)
            }
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Thursday 19 November 2026 · 0 words").assertIsDisplayed()
        compose.onNodeWithContentDescription("The page").performScrollTo().assertIsDisplayed().performTextInput("Still writing")
        compose.onNodeWithText("Thursday 19 November 2026 · 2 words").assertExists()
        compose.onNodeWithText("Keep this page").performScrollTo().assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun todayDark() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock)
        pumpUntil { vm.state.value.loaded }
        shoot("today-dark", ThemeMode.Dark) { EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm) }
    }

    @Test
    fun keepingAPageAnswersWithThePassageBelow() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock)
        pumpUntil { vm.state.value.loaded }
        compose.setContent { LyceumTheme(ThemeMode.Light) { EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm) } }
        compose.onNodeWithContentDescription("The page").performTextInput("Finished the hard conversation I had been putting off.")
        compose.onNodeWithText("Keep this page").performScrollTo().performClick()
        pumpUntil { vm.state.value.quote != null }
        compose.waitForIdle()
        val quote = vm.state.value.quote!!
        // The page is kept, and the passage answers below it with its one attribution line.
        compose.onNodeWithText("Kept.").assertExists()
        compose.onNodeWithText("“${quote.text}”").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(quote.attribution).assertExists()
        runBlocking { check(entries.get(today)?.body == "Finished the hard conversation I had been putting off.") }
        // Writing again brings the words back and hides the passage until the page is kept again.
        compose.onNodeWithContentDescription("The page").performTextInput(" More.")
        compose.waitForIdle()
        compose.onNodeWithText("“${quote.text}”").assertDoesNotExist()
        compose.onNodeWithText("Keep this page").assertIsEnabled()
    }

    @Test
    fun todayKeptLight() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock)
        pumpUntil { vm.state.value.loaded }
        vm.setBody("Finished the hard conversation I had been putting off. My voice shook, but I said what I meant.")
        vm.save()
        pumpUntil { vm.state.value.quote != null }
        shoot("today-kept-light", ThemeMode.Light) { EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm) }
    }

    @Test
    fun weekLivesInTheMargin() {
        val entries = EntryRepository(db, clock)
        runBlocking {
            entries.save(Entry(LocalDate.of(2026, 11, 16), "", "A long walk by the river before work, then rain all afternoon.", null, null, emptyList()))
            entries.save(Entry(LocalDate.of(2026, 11, 18), "", "Short.", null, null, emptyList()))
        }
        val vm = WeekViewModel(entries, clock)
        shoot("week-light", ThemeMode.Light) { WeekScreen(onOpen = {}, viewModel = vm) }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithContentDescription("Monday 16 November: A long walk by the river before work…, 12 words").assertIsDisplayed()
        // A past day without a page says so plainly; today says nothing more; days to come are blank.
        compose.onNodeWithContentDescription("Tuesday 17 November. No page.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Thursday 19 November. Nothing yet today.").assertExists()
        compose.onNodeWithContentDescription("Friday 20 November.").assertExists()
        compose.onNodeWithContentDescription("Wednesday 18 November: Short., 1 word").assertExists()
    }

    @Test
    fun journalLight() {
        val (entries, _) = seed()
        val vm = JournalViewModel(entries, clock)
        shoot("journal-light", ThemeMode.Light) { JournalScreen(onOpen = {}, onWrite = {}, onOpenSettings = {}, viewModel = vm) }
    }

    @Test
    fun weekDark() {
        val (entries, _) = seed()
        val vm = WeekViewModel(entries, clock)
        shoot("week-dark", ThemeMode.Dark) { WeekScreen(onOpen = {}, viewModel = vm) }
        compose.onNodeWithText("What you learned").assertExists()
    }

    @Test
    fun entryLight() {
        val (entries, _) = seed()
        val vm = EntryViewModel(SavedStateHandle(mapOf("date" to today.minusDays(3).toString())), entries, clock)
        shoot("entry-light", ThemeMode.Light) { EntryScreen(onBack = {}, onEdit = {}, viewModel = vm) }
    }

    @Test
    fun searchDark() {
        val (entries, _) = seed()
        val vm = SearchViewModel(entries, clock).apply { setQuery("walk") }
        shoot("search-dark", ThemeMode.Dark) { SearchScreen(onOpen = {}, viewModel = vm) }
        compose.onNodeWithText("Learned: Walking first makes the day kinder").assertExists()
    }

    @Test
    fun promptsLight() {
        val (_, prompts) = seed()
        val vm = PromptsViewModel(prompts)
        shoot("prompts-light", ThemeMode.Light) { PromptsScreen(onBack = {}, viewModel = vm) }
    }

    @Test
    fun quoteLight() {
        // A passage Socrates speaks, so it shows Plato as author and Socrates as speaker.
        val quote = cc.toolcrate.lyceum.quotes.Quotes.all.first { it.title == "Apology" && it.ref == "38a" }
        shoot("quote-light", ThemeMode.Light) {
            Box(Modifier.fillMaxSize().background(LyceumTheme.paper.page).padding(20.dp)) { QuoteContent(quote) }
        }
    }

    @Test
    fun lockDark() {
        val store = SettingsStore(PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } })
        shoot("lock-dark", ThemeMode.Dark) { LockScreen(AppLock(store, clock), biometric = false) }
    }

    private fun settingsViewModel(store: SettingsStore): SettingsViewModel {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        val (entries, prompts) = seed()
        return SettingsViewModel(
            store, ReminderScheduler(WorkManager.getInstance(context), store, clock), AppLock(store, clock),
            JournalPorter(entries, prompts, clock), DocumentIo(context), TodayWidgets(context),
        )
    }

    private fun newStore() = SettingsStore(PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } })

    @Test
    @Config(qualifiers = "w411dp-h2600dp-xxhdpi")
    fun settingsLight() {
        val store = newStore()
        val vm = settingsViewModel(store)
        shoot("settings-light", ThemeMode.Light) {
            SettingsScreen(onBack = {}, onOpenPrompts = {}, onOpenAbout = {}, viewModel = vm, backup = { Text("Backup section") })
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h2600dp-xxhdpi")
    fun settingsLockedDark() {
        val store = newStore()
        runBlocking { store.setLock(true, false) }
        val vm = settingsViewModel(store)
        shoot("settings-dark", ThemeMode.Dark) {
            SettingsScreen(onBack = {}, onOpenPrompts = {}, onOpenAbout = {}, viewModel = vm, backup = { Text("Backup section") })
        }
    }

    @Test
    fun coverPage() {
        shoot("cover", ThemeMode.Light) { cc.toolcrate.lyceum.ui.components.CoverPage(cc.toolcrate.lyceum.ui.components.LyceumIdentity) }
    }

    @Test
    fun todayTideDark() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock)
        pumpUntil { vm.state.value.loaded }
        vm.setBody("A few lines.")
        shoot("today-tide-dark", ThemeMode.Dark, cc.toolcrate.lyceum.ui.theme.Accent.Tide) { EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm) }
    }

    @Test
    fun todaySlateLight() {
        val (entries, prompts) = seed()
        val vm = EditorViewModel(SavedStateHandle(), entries, prompts, PendingGoal(), TodayWidgets(ApplicationProvider.getApplicationContext()), cc.toolcrate.lyceum.data.drafts.DraftStore(java.nio.file.Files.createTempDirectory("drafts").toFile()), clock)
        pumpUntil { vm.state.value.loaded }
        vm.setBody("A few lines.")
        shoot("today-slate-light", ThemeMode.Light, cc.toolcrate.lyceum.ui.theme.Accent.Slate) { EditorScreen(onBack = null, onOpenSettings = {}, viewModel = vm) }
    }

    @Test
    fun aboutLight() {
        shoot("about-light", ThemeMode.Light) { AboutScreen(onBack = {}) }
    }
}
