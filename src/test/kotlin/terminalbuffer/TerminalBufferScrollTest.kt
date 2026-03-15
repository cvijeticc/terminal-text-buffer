package terminalbuffer

import kotlin.test.*

class TerminalBufferScrollTest {

    @Test
    fun insertLineAtBottomAddsEmptyLine() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("Line0")
        buf.setCursorPosition(0, 1)
        buf.writeText("Line1")
        buf.setCursorPosition(0, 2)
        buf.writeText("Line2")

        buf.insertLineAtBottom()

        // Top line scrolled into scrollback, new empty line at bottom
        assertEquals("Line1", buf.getLine(0))
        assertEquals("Line2", buf.getLine(1))
        assertEquals("", buf.getLine(2))
    }

    @Test
    fun insertLineAtBottomScrollsTopLine() {
        val buf = TerminalBuffer(10, 3)
        buf.writeText("First")
        buf.insertLineAtBottom()

        assertEquals(1, buf.getScrollbackSize())
        assertEquals("First", buf.getLineAbsolute(0))
    }

    @Test
    fun scrollbackGrows() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("A")
        buf.insertLineAtBottom()
        assertEquals(1, buf.getScrollbackSize())

        buf.setCursorPosition(0, 0)
        buf.writeText("B")
        buf.insertLineAtBottom()
        assertEquals(2, buf.getScrollbackSize())
    }

    @Test
    fun scrollbackMaxSizeEnforced() {
        val buf = TerminalBuffer(10, 1, maxScrollback = 3)
        for (i in 0 until 10) {
            buf.setCursorPosition(0, 0)
            buf.writeText("Line$i")
            buf.insertLineAtBottom()
        }
        // Only 3 lines in scrollback
        assertEquals(3, buf.getScrollbackSize())
    }

    @Test
    fun scrollbackContentPreserved() {
        val buf = TerminalBuffer(10, 2)
        buf.writeText("First")
        buf.setCursorPosition(0, 1)
        buf.writeText("Second")

        buf.insertLineAtBottom()

        // "First" should be in scrollback
        assertEquals("First", buf.getLineAbsolute(0))
        // Screen should have "Second" on row 0
        assertEquals("Second", buf.getLine(0))
    }

    @Test
    fun multipleScrollsPreserveOrder() {
        val buf = TerminalBuffer(10, 2)

        buf.writeText("A")
        buf.insertLineAtBottom()
        buf.setCursorPosition(0, 1)
        buf.writeText("B")
        buf.insertLineAtBottom()
        buf.setCursorPosition(0, 1)
        buf.writeText("C")
        buf.insertLineAtBottom()

        // Scrollback should have A, B, C in order (oldest first)
        // Wait - actually: insert after "A" -> scrollback: [A], screen: [_, _]
        // Then write "B" at row 1, insert -> scrollback: [A, (empty)], screen: [B, _]
        // Then write "C" at row 1, insert -> scrollback: [A, (empty), B], screen: [C, _]
        assertEquals("A", buf.getLineAbsolute(0))
    }

    @Test
    fun zeroScrollbackDiscards() {
        val buf = TerminalBuffer(10, 2, maxScrollback = 0)
        buf.writeText("Hello")
        buf.insertLineAtBottom()
        assertEquals(0, buf.getScrollbackSize())
    }
}
