package cc.toolcrate.lyceum.quotes

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** What a passage speaks to. The passage shown after saving is chosen by theme. */
enum class Theme { Reflection, Habit, Endurance, Balance, Practice, Joy, Choice, Friendship }

/**
 * A passage from a classic text (Aristotle, Plato, the Stoics, Cicero, Plutarch…) in the
 * translator's words, as a whole sentence (the family's quotation rules in docs/family-look.md). The app shows it in inverted commas. Socrates wrote nothing; his words
 * come to us through Plato's dialogues, so a passage he speaks is cited as "Socrates, in Plato's
 * Apology 38a" (the family rule in docs/family-look.md).
 */
data class Quote(
    val text: String,
    val author: String,
    val title: String,
    /**
     * Book.chapter and Bekker page for Aristotle ("II.1, 1103b"); Stephanus section for Plato ("38a");
     * otherwise the work's own parts ("I.2" for Epictetus, "14" for a section of Isocrates).
     */
    val ref: String,
    val translator: String,
    val speaker: String?,
    val theme: Theme,
) {
    /** "Aristotle, Nicomachean Ethics II.1, 1103b", or for a speaker in a dialogue "Socrates, in Plato's Apology 38a". */
    val citation: String get() = if (speaker != null) "$speaker, in $author's $title $ref" else "$author, $title $ref"

    /**
     * The one quiet line beneath a passage (docs/family-look.md): "Aristotle, Nicomachean Ethics
     * II.1, 1103b, tr. H. Rackham" or "Socrates, in Plato's Apology 38a, tr. H. N. Fowler".
     */
    val attribution: String get() = "$citation, tr. $translator"
}

/**
 * The passages, from `quotes.json` (bundled with the app). Every one is checked word for word against
 * the translation it cites, at the place it cites, by `tools/verify_quotes.py`. Only the public-domain
 * translations agreed in docs/family-look.md are used, as published by the Perseus Digital Library
 * (CC BY-SA 4.0).
 */
object Quotes {
    @Serializable
    private data class Work(val author: String, val title: String, val translator: String, val year: Int)

    @Serializable
    private data class Entry(val text: String, val work: String, val ref: String, val theme: String, val speaker: String? = null)

    @Serializable
    private data class File(val works: Map<String, Work>, val quotes: List<Entry>)

    val all: List<Quote> by lazy {
        val text = checkNotNull(Quotes::class.java.getResourceAsStream("/quotes.json")) { "quotes.json is missing" }
            .bufferedReader().use { it.readText() }
        val file = Json { ignoreUnknownKeys = true }.decodeFromString(File.serializer(), text)
        file.quotes.map { q ->
            val work = file.works.getValue(q.work)
            Quote(q.text, work.author, work.title, q.ref, work.translator, q.speaker, Theme.valueOf(q.theme))
        }
    }

    fun ofTheme(theme: Theme): List<Quote> = all.filter { it.theme == theme }
}
