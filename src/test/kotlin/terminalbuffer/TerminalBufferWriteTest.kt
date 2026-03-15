package terminalbuffer

import kotlin.test.*

class TerminalBufferWriteTest {

    @Test
    fun writeSimpleText() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("Hello")
        assertEquals("Hello", buf.getLine(0))
    }

    @Test
    fun writeMovesCursor() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("Hello")
        assertEquals(CursorPosition(5, 0), buf.getCursorPosition())
    }

    @Test
    fun writeAtMiddleOfLine() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(5, 0)
        buf.writeText("XY")
        assertEquals("XY", buf.getLine(0).trim())
        // Characters at 0-4 should still be spaces
        assertEquals(" ", buf.getCharAt(0, 0))
        assertEquals(" ", buf.getCharAt(4, 0))
        assertEquals("X", buf.getCharAt(5, 0))
        assertEquals("Y", buf.getCharAt(6, 0))
    }

    @Test
    fun writeOverwritesExisting() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("ABCDE")
        buf.setCursorPosition(1, 0)
        buf.writeText("XY")
        assertEquals("AXYDE", buf.getLine(0))
    }

    @Test
    fun writeStopsAtRightEdge() {
        val buf = TerminalBuffer(5, 1)
        buf.writeText("ABCDEFGH")
        assertEquals("ABCDE", buf.getLine(0))
        assertEquals(CursorPosition(4, 0), buf.getCursorPosition())
    }

    @Test
    fun writeEmptyString() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("")
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
        assertEquals("", buf.getLine(0))
    }

    @Test
    fun writePreservesOtherLines() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("Line0")
        buf.setCursorPosition(0, 2)
        buf.writeText("Line2")
        assertEquals("Line0", buf.getLine(0))
        assertEquals("", buf.getLine(1))
        assertEquals("Line2", buf.getLine(2))
    }

    @Test
    fun writeMultipleSegments() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("AB")
        buf.setCursorPosition(5, 0)
        buf.writeText("CD")
        assertEquals("AB", buf.getLine(0).substring(0, 2))
        assertEquals("CD", buf.getLine(0).substring(5, 7))
    }

    @Test
    fun writeOnDifferentRows() {
        val buf = TerminalBuffer(80, 24)
        buf.writeText("Row0")
        buf.setCursorPosition(0, 1)
        buf.writeText("Row1")
        buf.setCursorPosition(0, 2)
        buf.writeText("Row2")
        assertEquals("Row0", buf.getLine(0))
        assertEquals("Row1", buf.getLine(1))
        assertEquals("Row2", buf.getLine(2))
    }

    @Test
    fun fillLineWithCharacter() {
        val buf = TerminalBuffer(5, 3)
        buf.setCursorPosition(0, 1)
        buf.fillLine("X")
        assertEquals("XXXXX", buf.getLine(1))
        // Other lines unaffected
        assertEquals("", buf.getLine(0))
        assertEquals("", buf.getLine(2))
    }

    @Test
    fun fillLineEmpty() {
        val buf = TerminalBuffer(5, 3)
        buf.writeText("Hello")
        buf.fillLine(null)
        assertEquals("", buf.getLine(0))
    }

    @Test
    fun fillLineDoesNotMoveCursor() {
        val buf = TerminalBuffer(10, 5)
        buf.setCursorPosition(3, 2)
        buf.fillLine("X")
        assertEquals(CursorPosition(3, 2), buf.getCursorPosition())
    }
}
