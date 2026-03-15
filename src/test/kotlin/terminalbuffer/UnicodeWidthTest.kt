package terminalbuffer

import kotlin.test.*

class UnicodeWidthTest {

    @Test
    fun asciiIsWidth1() {
        assertEquals(1, UnicodeWidth.wcwidth('A'.code))
        assertEquals(1, UnicodeWidth.wcwidth('z'.code))
        assertEquals(1, UnicodeWidth.wcwidth('0'.code))
        assertEquals(1, UnicodeWidth.wcwidth('!'.code))
        assertEquals(1, UnicodeWidth.wcwidth(' '.code))
    }

    @Test
    fun cjkUnifiedIdeographIsWidth2() {
        assertEquals(2, UnicodeWidth.wcwidth(0x4E00)) // first CJK unified
        assertEquals(2, UnicodeWidth.wcwidth(0x9FFF)) // last CJK unified
    }

    @Test
    fun hiraganaIsWidth2() {
        assertEquals(2, UnicodeWidth.wcwidth(0x3042)) // hiragana 'a'
    }

    @Test
    fun hangulIsWidth2() {
        assertEquals(2, UnicodeWidth.wcwidth(0xAC00)) // first hangul syllable
    }

    @Test
    fun fullwidthLatinIsWidth2() {
        assertEquals(2, UnicodeWidth.wcwidth(0xFF21)) // fullwidth 'A'
    }

    @Test
    fun combiningCharIsWidth0() {
        assertEquals(0, UnicodeWidth.wcwidth(0x0300)) // combining grave accent
        assertEquals(0, UnicodeWidth.wcwidth(0x0301)) // combining acute accent
    }

    @Test
    fun controlCharIsNegative1() {
        assertEquals(-1, UnicodeWidth.wcwidth(0x01)) // SOH
        assertEquals(-1, UnicodeWidth.wcwidth(0x1F)) // US
        assertEquals(-1, UnicodeWidth.wcwidth(0x7F)) // DEL
    }

    @Test
    fun nullIsWidth0() {
        assertEquals(0, UnicodeWidth.wcwidth(0))
    }

    @Test
    fun commonEmojiIsWidth2() {
        assertEquals(2, UnicodeWidth.wcwidth(0x1F600)) // grinning face
        assertEquals(2, UnicodeWidth.wcwidth(0x1F4A9)) // pile of poo
        assertEquals(2, UnicodeWidth.wcwidth(0x1F680)) // rocket
    }

    @Test
    fun stringWidthASCII() {
        assertEquals(5, UnicodeWidth.stringWidth("Hello"))
    }

    @Test
    fun stringWidthMixed() {
        // "A" (1) + CJK char (2) + "B" (1) = 4
        assertEquals(4, UnicodeWidth.stringWidth("A\u4e00B"))
    }

    @Test
    fun stringWidthEmpty() {
        assertEquals(0, UnicodeWidth.stringWidth(""))
    }

    @Test
    fun charWidthNormal() {
        assertEquals(1, UnicodeWidth.charWidth("A"))
        assertEquals(2, UnicodeWidth.charWidth("\u4e00"))
    }

    @Test
    fun charWidthEmpty() {
        assertEquals(0, UnicodeWidth.charWidth(""))
    }

    @Test
    fun variationSelectorsAreWidth0() {
        assertEquals(0, UnicodeWidth.wcwidth(0xFE0F)) // VS16
        assertEquals(0, UnicodeWidth.wcwidth(0xFE00)) // VS1
    }

    @Test
    fun katakanaIsWidth2() {
        assertEquals(2, UnicodeWidth.wcwidth(0x30A2)) // katakana 'a'
    }
}
