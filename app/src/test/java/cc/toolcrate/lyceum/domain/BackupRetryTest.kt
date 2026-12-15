package cc.toolcrate.lyceum.domain

import cc.toolcrate.lyceum.domain.BackupRetry.Next
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRetryTest {
    @Test
    fun aPassingProblemIsTriedAgainAFewTimesThenNoted() {
        assertEquals(Next.Done, BackupRetry.next(ok = true, passing = false, attempt = 0))
        assertEquals(Next.TryAgain, BackupRetry.next(ok = false, passing = true, attempt = 0))
        assertEquals(Next.TryAgain, BackupRetry.next(ok = false, passing = true, attempt = 2))
        assertEquals(Next.LeaveNote, BackupRetry.next(ok = false, passing = true, attempt = 3))
        assertEquals(Next.LeaveNote, BackupRetry.next(ok = false, passing = false, attempt = 0))
    }

    @Test
    fun whichProblemsPass() {
        assertTrue(BackupRetry.isPassing(null))
        assertTrue(BackupRetry.isPassing(503))
        assertTrue(BackupRetry.isPassing(429))
        assertFalse(BackupRetry.isPassing(401))
        assertFalse(BackupRetry.isPassing(403))
        assertFalse(BackupRetry.isPassing(404))
    }
}
