package terminalbuffer

import kotlin.test.*

class TerminalBufferContentTest {

    @Test
    fun getCharAtReturnsCorrectChar() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("ABC")
        assertEquals("A", buf.getCharAt(0, 0))
        assertEquals("B", buf.getCharAt(1, 0))
        assertEquals("C", buf.getCharAt(2, 0))
    }

    @Test
    fun getCharAtEmptyCell() {
        val buf = TerminalBuffer(10, 3)
        assertEquals(" ", buf.getCharAt(5, 0))
    }

    @Test
    fun getCharAtAbsoluteInScrollback() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("Scrolled")
        buf.insertLineAtBottom()
        assertEquals("S", buf.getCharAtAbsolute(0, 0))
        assertEquals("c", buf.getCharAtAbsolute(1, 0))
    }

    @Test
    fun getCharAtAbsoluteInScreen() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("Old")
        buf.insertLineAtBottom()
        buf.setCursorPosition(0, 0)
        buf.writeText("New")
        // Scrollback row 0 = "Old", screen row 0 = absolute row 1 = "New..."
        // Actually after insertLineAtBottom: old screen row 0 ("Old") -> scrollback
        // screen has: [old row 1 (empty), new empty line]
        // Then we write "New" at screen row 0
        assertEquals("N", buf.getCharAtAbsolute(0, 1))
    }

    @Test
    fun getAttributesAtReturnsSet() {
        val buf = TerminalBuffer(10, 3)
        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.CYAN))
        buf.writeText("X")
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.CYAN), buf.getAttributesAt(0, 0).foreground)
    }

    @Test
    fun getLineReturnsText() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Hello")
        assertEquals("Hello", buf.getLine(0))
    }

    @Test
    fun getLineTrimsTrailingSpaces() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Hi")
        assertEquals("Hi", buf.getLine(0))
        assertEquals(2, buf.getLine(0).length)
    }

    @Test
    fun getScreenContent() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Row0")
        buf.setCursorPosition(0, 1)
        buf.writeText("Row1")
        buf.setCursorPosition(0, 2)
        buf.writeText("Row2")
        assertEquals("Row0\nRow1\nRow2", buf.getScreenContent())
    }

    @Test
    fun getScreenContentEmptyBuffer() {
        val buf = TerminalBuffer(5, 3)
        assertEquals("\n\n", buf.getScreenContent())
    }

    @Test
    fun getFullContent() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("First")
        buf.insertLineAtBottom()
        buf.setCursorPosition(0, 0)
        buf.writeText("Second")
        // Full content: scrollback "First" + screen "Second" + screen empty
        val full = buf.getFullContent()
        assertTrue(full.startsWith("First"))
        assertTrue(full.contains("Second"))
    }

    @Test
    fun getScrollbackSize() {
        val buf = TerminalBuffer(10, 2)
        assertEquals(0, buf.getScrollbackSize())
        buf.insertLineAtBottom()
        assertEquals(1, buf.getScrollbackSize())
        buf.insertLineAtBottom()
        assertEquals(2, buf.getScrollbackSize())
    }

    @Test
    fun getTotalLineCount() {
        val buf = TerminalBuffer(10, 3)
        assertEquals(3, buf.getTotalLineCount())
        buf.insertLineAtBottom()
        assertEquals(4, buf.getTotalLineCount())
    }

    @Test
    fun getLineAbsolute() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("First")
        buf.insertLineAtBottom()
        buf.setCursorPosition(0, 1)
        buf.writeText("Third")

        assertEquals("First", buf.getLineAbsolute(0))
    }
}
