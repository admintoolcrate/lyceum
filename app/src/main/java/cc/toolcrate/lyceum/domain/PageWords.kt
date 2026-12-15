package cc.toolcrate.lyceum.domain

/** Like the website demo, count runs of non-whitespace in the page body only. */
fun pageWords(body: String): Int {
    var count = 0
    var inWord = false
    for (character in body) {
        val space = character.isWhitespace()
        if (!space && !inWord) count++
        inWord = !space
    }
    return count
}
