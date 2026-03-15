package terminalbuffer

import kotlin.test.*

class TerminalBufferBasicTest {

    @Test
    fun createWithDimensions() {
        val buf = TerminalBuffer(80, 24)
        assertEquals(80, buf.width)
        assertEquals(24, buf.height)
    }

    @Test
    fun initialCursorAtOrigin() {
        val buf = TerminalBuffer(80, 24)
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }

    @Test
    fun initialScreenIsEmpty() {
        val buf = TerminalBuffer(10, 5)
        for (row in 0 until 5) {
            for (col in 0 until 10) {
                assertEquals(" ", buf.getCharAt(col, row))
                assertEquals(TextAttributes.DEFAULT, buf.getAttributesAt(col, row))
            }
        }
    }

    @Test
    fun initialScrollbackEmpty() {
        val buf = TerminalBuffer(80, 24)
        assertEquals(0, buf.getScrollbackSize())
    }

    @Test
    fun defaultMaxScrollback() {
        val buf = TerminalBuffer(80, 24)
        assertEquals(1000, buf.maxScrollback)
    }

    @Test
    fun customMaxScrollback() {
        val buf = TerminalBuffer(80, 24, maxScrollback = 500)
        assertEquals(500, buf.maxScrollback)
    }

    @Test
    fun totalLineCountEqualsHeight() {
        val buf = TerminalBuffer(80, 24)
        assertEquals(24, buf.getTotalLineCount())
    }

    @Test
    fun smallBuffer1x1() {
        val buf = TerminalBuffer(1, 1)
        assertEquals(1, buf.width)
        assertEquals(1, buf.height)
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }
}
