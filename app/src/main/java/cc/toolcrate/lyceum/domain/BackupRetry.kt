package cc.toolcrate.lyceum.domain

/**
 * What the weekly backup does after a try. A passing problem (no connection, Google busy) is tried
 * again a few times over the next hours instead of waiting a whole week; anything else, or a
 * problem that lasts, leaves a note in Settings and waits for the next week.
 */
object BackupRetry {
    /** Tries after the first; with WorkManager's backoff from 30 minutes, the last is some hours later. */
    const val MAX_RETRIES = 3

    enum class Next { Done, TryAgain, LeaveNote }

    fun next(ok: Boolean, passing: Boolean, attempt: Int): Next = when {
        ok -> Next.Done
        passing && attempt < MAX_RETRIES -> Next.TryAgain
        else -> Next.LeaveNote
    }

    /** Problems worth another try soon: Google busy or failing (429, 5xx), or no answer at all (null). */
    fun isPassing(httpCode: Int?): Boolean = httpCode == null || httpCode == 429 || httpCode in 500..599
}
