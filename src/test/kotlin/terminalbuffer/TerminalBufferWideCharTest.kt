package terminalbuffer

import kotlin.test.*

class TerminalBufferWideCharTest {

    @Test
    fun writeCJKCharacter() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("\u4e00") // CJK unified ideograph
        assertEquals("\u4e00", buf.getCharAt(0, 0))
        assertEquals(2, buf.getCursorPosition().column)
    }

    @Test
    fun writeCJKPlaceholderCreated() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("\u4e00")
        // Column 1 should be the placeholder
        val line = buf.getLine(0)
        assertEquals("\u4e00", buf.getCharAt(0, 0))
        // Reading the placeholder cell should return the primary character
        assertEquals("\u4e00", buf.getCharAt(1, 0))
    }

    @Test
    fun writeCJKAtEndOfLine() {
        val buf = TerminalBuffer(5, 3)
        buf.setCursorPosition(4, 0) // Last column
        buf.writeText("\u4e00") // Needs 2 columns — doesn't fit
        // Should place a space instead
        assertEquals(" ", buf.getCharAt(4, 0))
    }

    @Test
    fun overwriteHalfOfWideChar() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("\u4e00") // Occupies cols 0-1
        buf.setCursorPosition(0, 0)
        buf.writeText("A") // Overwrite col 0 — should clean up col 1
        assertEquals("A", buf.getCharAt(0, 0))
        assertEquals(" ", buf.getCharAt(1, 0))
    }

    @Test
    fun overwritePlaceholderOfWideChar() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("\u4e00") // Occupies cols 0-1
        buf.setCursorPosition(1, 0)
        buf.writeText("B") // Overwrite placeholder — should clean up primary at col 0
        assertEquals(" ", buf.getCharAt(0, 0))
        assertEquals("B", buf.getCharAt(1, 0))
    }

    @Test
    fun mixedASCIIAndCJK() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("A\u4e00B")
        assertEquals("A", buf.getCharAt(0, 0))
        assertEquals("\u4e00", buf.getCharAt(1, 0))
        assertEquals("\u4e00", buf.getCharAt(2, 0)) // placeholder
        assertEquals("B", buf.getCharAt(3, 0))
    }

    @Test
    fun fillLineWithWideChar() {
        val buf = TerminalBuffer(6, 3)
        buf.fillLine("\u4e00")
        assertEquals("\u4e00", buf.getCharAt(0, 0))
        assertEquals("\u4e00", buf.getCharAt(2, 0))
        assertEquals("\u4e00", buf.getCharAt(4, 0))
    }

    @Test
    fun wideCharAttributesPreserved() {
        val buf = TerminalBuffer(10, 3)
        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
        buf.writeText("\u4e00")
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.RED), buf.getAttributesAt(0, 0).foreground)
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.RED), buf.getAttributesAt(1, 0).foreground)
    }

    @Test
    fun consecutiveWideChars() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("\u4e00\u4e01\u4e02")
        assertEquals("\u4e00", buf.getCharAt(0, 0))
        assertEquals("\u4e01", buf.getCharAt(2, 0))
        assertEquals("\u4e02", buf.getCharAt(4, 0))
        assertEquals(6, buf.getCursorPosition().column)
    }

    @Test
    fun wideCharInWidth1Buffer() {
        val buf = TerminalBuffer(1, 1)
        buf.writeText("\u4e00") // Can't fit — should get space
        assertEquals(" ", buf.getCharAt(0, 0))
    }

    @Test
    fun insertWideChar() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("AB")
        buf.setCursorPosition(0, 0)
        buf.insertText("\u4e00")
        assertEquals("\u4e00", buf.getCharAt(0, 0))
        // A and B should be pushed right
        assertEquals("A", buf.getCharAt(2, 0))
        assertEquals("B", buf.getCharAt(3, 0))
    }
}
