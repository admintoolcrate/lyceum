package cc.toolcrate.lyceum.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The journal as a plain text file: every page in date order, readable in any text editor, on any
 * device, for as long as there are text files. It is for reading, not for importing again; the
 * JSON export is the one Lyceum reads back.
 */
object PlainText {
    private val day = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)

    fun format(entries: List<Entry>, exportedOn: LocalDate): String = buildString {
        val pages = entries.sortedBy { it.date }
        append("Lyceum journal\n")
        append("Exported on ").append(exportedOn.format(day)).append(". ")
        append(if (pages.size == 1) "1 page." else "${pages.size} pages.").append('\n')
        for (page in pages) {
            append("\n\n").append(page.date.format(day)).append('\n')
            append("=".repeat(page.date.format(day).length)).append('\n')
            if (page.prompt.isNotBlank()) append('\n').append(page.prompt.trim()).append('\n')
            if (page.body.isNotBlank()) append('\n').append(page.body.trimEnd()).append('\n')
            val notes = buildList {
                page.mood?.let { add("Mood: ${it.label}") }
                page.learned?.takeIf { it.isNotBlank() }?.let { add("One thing I learned: ${it.trim()}") }
                if (page.tags.isNotEmpty()) add("Tags: ${page.tags.joinToString(", ")}")
                page.goal?.let { add("Stagira goal: ${it.title.ifBlank { it.id }}") }
            }
            if (notes.isNotEmpty()) {
                append('\n')
                notes.forEach { append(it).append('\n') }
            }
        }
    }
}
