package cc.toolcrate.lyceum.domain

/**
 * How many words a page holds, for the margin beside it (docs/family-look.md, "Each app's own":
 * Lyceum's margin holds the date and the word count). A word is a run of letters or digits, with
 * apostrophes and hyphens inside it ("don't", "well-meant" are one word each). Only ever shown
 * beside one page; never added up across days.
 */
object WordCount {
    private val word = Regex("[\\p{L}\\p{N}]+(?:['’-][\\p{L}\\p{N}]+)*")

    fun of(text: String): Int = word.findAll(text).count()

    /** "1 word", "42 words": the margin's label, in lower case like the rest of it. */
    fun label(count: Int): String = if (count == 1) "1 word" else "$count words"
}
