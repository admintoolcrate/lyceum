package cc.toolcrate.lyceum.security

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import cc.toolcrate.lyceum.TestClock
import cc.toolcrate.lyceum.data.settings.SettingsStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowSystemClock
import java.io.File
import java.time.Duration

/** When the journal locks again after time away, and when a trip the app started is let through. */
@RunWith(RobolectricTestRunner::class)
class AppLockTest {
    private fun lockedApp(): AppLock = runBlocking {
        val store = SettingsStore(PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } })
        store.setLock(true, false) // Lock after: 1 minute, the default.
        AppLock(store, TestClock()).also { it.start(); it.unlock() }
    }

    private fun away(lock: AppLock, minutes: Long) = runBlocking {
        lock.onBackground()
        ShadowSystemClock.advanceBy(Duration.ofMinutes(minutes))
        lock.onForeground()
    }

    @Test
    fun locksAfterTimeAway() {
        val lock = lockedApp()
        away(lock, 2)
        assertTrue(lock.locked.value)
    }

    @Test
    fun aPickerTheAppOpenedDoesntLock() {
        val lock = lockedApp()
        lock.expectReturn()
        away(lock, 2)
        assertFalse(lock.locked.value)
    }

    @Test
    fun anExpectedTripThatNeverHappenedDoesntUnlockTheNextOne() {
        val lock = lockedApp()
        // Asked for a trip (a fingerprint prompt over the app, Google answering silently), but stayed.
        lock.expectReturn()
        ShadowSystemClock.advanceBy(Duration.ofMinutes(5))
        away(lock, 2)
        assertTrue(lock.locked.value)
    }

    @Test
    fun unlockingForgetsAPendingTrip() {
        val lock = lockedApp()
        lock.expectReturn()
        lock.unlock()
        away(lock, 2)
        assertTrue(lock.locked.value)
    }

    @Test
    fun aVeryLongExpectedTripLocksAnyway() {
        val lock = lockedApp()
        lock.expectReturn()
        away(lock, 30)
        assertTrue(lock.locked.value)
    }
}
