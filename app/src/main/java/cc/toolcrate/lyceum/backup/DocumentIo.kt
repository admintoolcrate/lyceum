package cc.toolcrate.lyceum.backup

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/** Reads and writes the files the user picked with the system file picker. */
@Singleton
class DocumentIo @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun write(uri: Uri, text: String) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
            ?: error("Couldn't open the file.")
    }

    /**
     * Reads a picked file as text. A file larger than [maxBytes] is refused before it is read in
     * full, so picking a video by mistake can't run the app out of memory.
     */
    suspend fun read(uri: Uri, maxBytes: Int = MAX_IMPORT_BYTES): String = withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openInputStream(uri) ?: error("Couldn't open the file.")
        stream.use { readLimited(it, maxBytes) }
    }

    companion object {
        /** Far more than decades of daily pages (a long page a day for 50 years is about 40 MB). */
        const val MAX_IMPORT_BYTES = 128 * 1024 * 1024

        fun readLimited(input: InputStream, maxBytes: Int): String {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                if (out.size() + n > maxBytes) throw JournalCodec.ImportException("This file is too large to be a Lyceum export.")
                out.write(buffer, 0, n)
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }
}
