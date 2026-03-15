package terminalbuffer

import kotlin.test.*

class TerminalBufferResizeTest {

    @Test
    fun resizeSameSize() {
        val buf = TerminalBuffer(10, 5)
        buf.writeText("Hello")
        buf.resize(10, 5)
        assertEquals("Hello", buf.getLine(0))
    }

    @Test
    fun resizeWider() {
        val buf = TerminalBuffer(5, 3)
        buf.writeText("Hello")
        buf.resize(10, 3)
        assertEquals(10, buf.width)
        assertEquals("Hello", buf.getLine(0))
    }

    @Test
    fun resizeNarrower() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Hello")
        buf.resize(3, 3)
        assertEquals(3, buf.width)
        // "Hello" should be reflowed: "Hel" + "lo"
    }

    @Test
    fun resizeTaller() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Hello")
        buf.resize(10, 5)
        assertEquals(5, buf.height)
        assertEquals("Hello", buf.getLine(0))
    }

    @Test
    fun resizeShorter() {
        val buf = TerminalBuffer(10, 5)
        buf.writeText("Line0")
        buf.setCursorPosition(0, 1)
        buf.writeText("Line1")
        buf.setCursorPosition(0, 2)
        buf.writeText("Line2")

        buf.resize(10, 2)
        assertEquals(2, buf.height)
    }

    @Test
    fun resizeCursorClamped() {
        val buf = TerminalBuffer(10, 10)
        buf.setCursorPosition(8, 8)
        buf.resize(5, 5)
        val pos = buf.getCursorPosition()
        assertTrue(pos.column < 5)
        assertTrue(pos.row < 5)
    }

    @Test
    fun resizeWideCharAtBoundary() {
        val buf = TerminalBuffer(6, 3)
        buf.writeText("A\u4e00B") // A at 0, wide at 1-2, B at 3
        buf.resize(2, 3)
        // Wide char at col 1 can't fit in width 2 with just 1 col remaining
        assertEquals(2, buf.width)
    }

    @Test
    fun resizePreservesScrollback() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("Scroll")
        buf.insertLineAtBottom()

        buf.resize(10, 2)
        assertEquals(1, buf.getScrollbackSize())
        assertEquals("Scroll", buf.getLineAbsolute(0))
    }

    @Test
    fun resizeNarrowerSplitsLongLine() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("ABCDEFGHIJ")
        buf.resize(5, 5)
        // 10-char line splits into 2 lines + 2 empty = 4 lines, fits in height=5
        // But the empty lines from the original 3 rows minus the 1 used = 2 empty
        // Total after split: ABCDE (wrapped), FGHIJ, empty, empty = 4 lines
        // With height=5 we have room. Check full content to verify
        val full = buf.getFullContent()
        assertTrue(full.contains("ABCDE"), "Full content should contain ABCDE: $full")
        assertTrue(full.contains("FGHIJ"), "Full content should contain FGHIJ: $full")
    }

    @Test
    fun resizeWiderUnwrapsWrappedLines() {
        val buf = TerminalBuffer(5, 3)
        // Insert text that will wrap
        buf.writeText("ABCDE")
        buf.setCursorPosition(0, 0)
        buf.insertText("XY")
        // After insert: "XYABC" on row 0 (wrapped), "DE" on row 1

        // Now resize wider — wrapped lines should be joined
        buf.resize(10, 3)
        assertEquals("XYABCDE", buf.getLine(0))
    }
}
