package cc.toolcrate.lyceum.domain

import java.time.LocalDate

/** What the weekly review gathers from a week's pages. No totals, no scores: just the words. */
data class WeekReview(
    val week: WeekRange,
    val entries: List<Entry>,
    /** Each "one thing I learned" line, by day, in order. */
    val learned: List<Pair<LocalDate, String>>,
    /** Tags the week used, most used first. */
    val tags: List<String>,
    /** The moods given, by day, in order. */
    val moods: List<Pair<LocalDate, Mood>>,
) {
    /**
     * Every day of the week in order, for the margin: each with its page, if there is one, the
     * page's first few words and how many words it holds. A day without a page has none of them.
     */
    val days: List<Day>
        get() = generateSequence(week.start) { it.plusDays(1) }.takeWhile { !it.isAfter(week.end) }
            .map { date ->
                val entry = entries.firstOrNull { it.date == date }
                Day(date, entry, entry?.let { opening(it.body.ifBlank { it.learned.orEmpty() }) }, entry?.let { pageWords(it.body) } ?: 0)
            }.toList()

    data class Day(val date: LocalDate, val entry: Entry?, val opening: String?, val words: Int)

    companion object {
        /** How many words of a page the week shows beside its day. */
        const val OPENING_WORDS = 8

        /** The first [max] words of [text] on one line, with "…" when there is more. */
        fun opening(text: String, max: Int = OPENING_WORDS): String {
            val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (words.size <= max) return words.joinToString(" ")
            return words.take(max).joinToString(" ").trimEnd(',', ';', ':', '.', '—', '–', '-') + "…"
        }

        fun of(week: WeekRange, entries: List<Entry>): WeekReview {
            val inWeek = entries.filter { it.date in week }.sortedBy { it.date }
            val tagCounts = inWeek.flatMap { it.tags }.groupingBy { it }.eachCount()
            return WeekReview(
                week = week,
                entries = inWeek,
                learned = inWeek.mapNotNull { e -> e.learned?.takeIf { it.isNotBlank() }?.let { e.date to it } },
                tags = tagCounts.entries.sortedWith(compareBy({ -it.value }, { it.key.lowercase() })).map { it.key },
                moods = inWeek.mapNotNull { e -> e.mood?.let { e.date to it } },
            )
        }
    }
}
