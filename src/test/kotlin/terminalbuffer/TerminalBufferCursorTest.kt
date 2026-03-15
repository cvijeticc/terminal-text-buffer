package terminalbuffer

import kotlin.test.*

class TerminalBufferCursorTest {

    @Test
    fun setCursorPosition() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(10, 5)
        assertEquals(CursorPosition(10, 5), buf.getCursorPosition())
    }

    @Test
    fun setCursorClampedToWidth() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(100, 5)
        assertEquals(CursorPosition(79, 5), buf.getCursorPosition())
    }

    @Test
    fun setCursorClampedToHeight() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(10, 50)
        assertEquals(CursorPosition(10, 23), buf.getCursorPosition())
    }

    @Test
    fun setCursorNegativeClampsToZero() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(-5, -3)
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }

    @Test
    fun moveCursorUp() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(0, 10)
        buf.moveCursorUp(3)
        assertEquals(CursorPosition(0, 7), buf.getCursorPosition())
    }

    @Test
    fun moveCursorUpStopsAtTop() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(0, 2)
        buf.moveCursorUp(10)
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }

    @Test
    fun moveCursorDown() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(0, 5)
        buf.moveCursorDown(3)
        assertEquals(CursorPosition(0, 8), buf.getCursorPosition())
    }

    @Test
    fun moveCursorDownStopsAtBottom() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(0, 20)
        buf.moveCursorDown(100)
        assertEquals(CursorPosition(0, 23), buf.getCursorPosition())
    }

    @Test
    fun moveCursorLeft() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(10, 0)
        buf.moveCursorLeft(3)
        assertEquals(CursorPosition(7, 0), buf.getCursorPosition())
    }

    @Test
    fun moveCursorLeftStopsAtZero() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(2, 0)
        buf.moveCursorLeft(10)
        assertEquals(CursorPosition(0, 0), buf.getCursorPosition())
    }

    @Test
    fun moveCursorRight() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(5, 0)
        buf.moveCursorRight(3)
        assertEquals(CursorPosition(8, 0), buf.getCursorPosition())
    }

    @Test
    fun moveCursorRightStopsAtEdge() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(78, 0)
        buf.moveCursorRight(10)
        assertEquals(CursorPosition(79, 0), buf.getCursorPosition())
    }

    @Test
    fun moveCursorByZero() {
        val buf = TerminalBuffer(80, 24)
        buf.setCursorPosition(5, 5)
        buf.moveCursorUp(0)
        buf.moveCursorDown(0)
        buf.moveCursorLeft(0)
        buf.moveCursorRight(0)
        assertEquals(CursorPosition(5, 5), buf.getCursorPosition())
    }
}
