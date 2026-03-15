package terminalbuffer

import kotlin.test.*

class TerminalBufferClearTest {

    @Test
    fun clearScreenResetsAllCells() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Hello")
        buf.setCursorPosition(0, 1)
        buf.writeText("World")

        buf.clearScreen()

        for (row in 0 until 3) {
            assertEquals("", buf.getLine(row))
        }
    }

    @Test
    fun clearScreenResetsCursor() {
        val buf = TerminalBuffer(10, 3)
        buf.setCursorPosition(5, 2)
        buf.clearScreen()
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }

    @Test
    fun clearScreenPreservesScrollback() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("Scroll")
        buf.insertLineAtBottom()
        assertEquals(1, buf.getScrollbackSize())

        buf.clearScreen()
        assertEquals(1, buf.getScrollbackSize())
        assertEquals("Scroll", buf.getLineAbsolute(0))
    }

    @Test
    fun clearAllResetsEverything() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("Hello")
        buf.insertLineAtBottom()
        buf.setCursorPosition(0, 0)
        buf.writeText("World")

        buf.clearAll()

        assertEquals("", buf.getLine(0))
        assertEquals("", buf.getLine(1))
        assertEquals(0, buf.getScrollbackSize())
    }

    @Test
    fun clearAllResetsCursor() {
        val buf = TerminalBuffer(10, 3)
        buf.setCursorPosition(5, 2)
        buf.clearAll()
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }

    @Test
    fun clearAllScrollbackSizeZero() {
        val buf = TerminalBuffer(10, 2)
        for (i in 0 until 5) {
            buf.insertLineAtBottom()
        }
        buf.clearAll()
        assertEquals(0, buf.getScrollbackSize())
        assertEquals(2, buf.getTotalLineCount())
    }
}
