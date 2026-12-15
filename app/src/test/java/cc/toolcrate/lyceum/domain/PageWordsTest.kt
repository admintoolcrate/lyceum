package cc.toolcrate.lyceum.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PageWordsTest {
    @Test
    fun whitespaceAndParagraphs() {
        assertEquals(0, pageWords(""))
        assertEquals(0, pageWords("  \n\t"))
        assertEquals(4, pageWords("  Don't  rush.\n\nTake\u00a0time.  "))
        assertEquals(1, pageWords("静かな朝"))
    }
}
