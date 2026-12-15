package cc.toolcrate.lyceum.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class WordCountTest {
    @Test fun emptyAndBlankHaveNone() {
        assertEquals(0, WordCount.of(""))
        assertEquals(0, WordCount.of("   \n\t "))
        assertEquals(0, WordCount.of("— … !?"))
    }

    @Test fun countsWords() {
        assertEquals(5, WordCount.of("A long walk by the"))
        assertEquals(3, WordCount.of("one\ntwo\n\nthree"))
    }

    @Test fun apostrophesAndHyphensStayInsideAWord() {
        assertEquals(3, WordCount.of("Don't say well-meant"))
        assertEquals(2, WordCount.of("It’s fine"))
    }

    @Test fun punctuationIsNotAWord() {
        assertEquals(4, WordCount.of("Rain, then sun. Then rain."))
    }

    @Test fun figuresAndOtherScriptsCount() {
        assertEquals(3, WordCount.of("Swam 20 lengths"))
        assertEquals(2, WordCount.of("Καλημέρα κόσμε"))
    }

    @Test fun label() {
        assertEquals("1 word", WordCount.label(1))
        assertEquals("0 words", WordCount.label(0))
        assertEquals("42 words", WordCount.label(42))
    }
}
