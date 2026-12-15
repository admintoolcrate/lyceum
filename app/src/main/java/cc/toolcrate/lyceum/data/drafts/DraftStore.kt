package cc.toolcrate.lyceum.data.drafts

import android.content.Context
import cc.toolcrate.lyceum.domain.GoalRef
import cc.toolcrate.lyceum.domain.Mood
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** A page as it stood in the editor, not yet saved. */
data class Draft(
    val body: String,
    val learned: String = "",
    val mood: Mood? = null,
    val tags: List<String> = emptyList(),
    val goal: GoalRef? = null,
)

/**
 * Unsaved pages, one small file per day, kept on the phone only (in the app's no-backup folder,
 * which Android never copies anywhere). A page half-written when the app is swiped away, crashes or
 * the phone restarts is still there the next time that day is opened. Saving the page, or choosing
 * "Leave" without saving, removes its draft.
 */
@Singleton
class DraftStore(private val dir: File) {
    @Inject constructor(@ApplicationContext context: Context) : this(File(context.noBackupFilesDir, "drafts"))

    private val lock = Mutex()
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @Serializable
    private data class DraftJson(
        val body: String,
        val learned: String = "",
        val mood: Int? = null,
        val tags: List<String> = emptyList(),
        val goalId: String? = null,
        val goalTitle: String? = null,
    )

    suspend fun get(date: LocalDate): Draft? = io {
        // A crash may have left an incomplete, private copy. Never restore it.
        temporaryFile(date).delete()
        val file = fileFor(date)
        if (!file.exists()) return@io null
        runCatching { json.decodeFromString(DraftJson.serializer(), file.readText(Charsets.UTF_8)) }
            .getOrNull()
            ?.let { Draft(it.body, it.learned, Mood.of(it.mood), it.tags, it.goalId?.let { id -> GoalRef(id, it.goalTitle.orEmpty()) }) }
    }

    /** Writes the draft whole, through a temporary file, so a crash mid-write never leaves half a draft. */
    suspend fun put(date: LocalDate, draft: Draft): Boolean = io {
        dir.mkdirs()
        val text = json.encodeToString(
            DraftJson.serializer(),
            DraftJson(draft.body, draft.learned, draft.mood?.value, draft.tags, draft.goal?.id, draft.goal?.title),
        )
        val tmp = temporaryFile(date)
        try {
            tmp.outputStream().use { stream ->
                stream.write(text.toByteArray(Charsets.UTF_8))
                stream.fd.sync()
            }
            // Both paths share the same private directory. Never unlink the last good
            // draft to retry a failed replacement.
            Files.move(tmp.toPath(), fileFor(date).toPath(), ATOMIC_MOVE)
            true
        } catch (_: IOException) {
            tmp.delete()
            false
        }
    }

    suspend fun clear(date: LocalDate) = io {
        temporaryFile(date).delete()
        fileFor(date).delete()
    }

    private fun temporaryFile(date: LocalDate) = File(dir, "$date.json.tmp")
    private fun fileFor(date: LocalDate) = File(dir, "$date.json")

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { lock.withLock { block() } }
}
