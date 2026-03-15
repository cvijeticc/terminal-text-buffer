package terminalbuffer

import kotlin.test.*

class TerminalBufferInsertTest {

    @Test
    fun insertPushesExistingRight() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("DE")
        buf.setCursorPosition(0, 0)
        buf.insertText("ABC")
        assertEquals("ABCDE", buf.getLine(0))
    }

    @Test
    fun insertAtEmptyLine() {
        val buf = TerminalBuffer(10, 3)
        buf.insertText("Hello")
        assertEquals("Hello", buf.getLine(0))
    }

    @Test
    fun insertMiddleOfLine() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("ACD")
        buf.setCursorPosition(1, 0)
        buf.insertText("B")
        assertEquals("ABCD", buf.getLine(0))
    }

    @Test
    fun insertWrapsToNextLine() {
        val buf = TerminalBuffer(5, 3)
        buf.writeText("ABCDE")
        buf.setCursorPosition(0, 0)
        buf.insertText("XY")
        // "XYABC" on row 0, "DE" wrapped to row 1
        assertEquals("XYABC", buf.getLine(0))
        assertEquals("DE", buf.getLine(1))
    }

    @Test
    fun insertCursorPositionAfter() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("World")
        buf.setCursorPosition(0, 0)
        buf.insertText("Hello")
        // Cursor should be after "Hello" (col 5)
        assertEquals(CursorPosition(5, 0), buf.getCursorPosition())
    }

    @Test
    fun insertCausesScroll() {
        val buf = TerminalBuffer(5, 2)
        buf.writeText("AAAAA")
        buf.setCursorPosition(0, 1)
        buf.writeText("BBBBB")
        // Both lines full. Insert at row 0 should cause overflow and scroll
        buf.setCursorPosition(0, 0)
        buf.insertText("XX")
        // After insert: row 0 had AAAAA, inserting XX pushes to XXAAA | AA wrapped
        // This wraps to row 1, pushing BBBBB down. But only 2 rows, so scrolls.
    }

    @Test
    fun insertEmptyString() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Hello")
        buf.setCursorPosition(2, 0)
        buf.insertText("")
        assertEquals("Hello", buf.getLine(0))
        assertEquals(CursorPosition(2, 0), buf.getCursorPosition())
    }

    @Test
    fun insertSingleCharacter() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("ABCD")
        buf.setCursorPosition(2, 0)
        buf.insertText("X")
        assertEquals("ABXCD", buf.getLine(0))
    }
}
