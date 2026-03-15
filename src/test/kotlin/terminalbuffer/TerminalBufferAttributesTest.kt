package terminalbuffer

import kotlin.test.*

class TerminalBufferAttributesTest {

    @Test
    fun defaultAttributesAreDefault() {
        val buf = TerminalBuffer(80, 24)
        assertEquals(TextAttributes.DEFAULT, buf.getAttributes())
    }

    @Test
    fun setForeground() {
        val buf = TerminalBuffer(80, 24)
        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.RED), buf.getAttributes().foreground)
        assertEquals(TerminalColor.Default, buf.getAttributes().background)
    }

    @Test
    fun setBackground() {
        val buf = TerminalBuffer(80, 24)
        buf.setBackground(TerminalColor.Ansi(TerminalColor.Standard.BLUE))
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.BLUE), buf.getAttributes().background)
        assertEquals(TerminalColor.Default, buf.getAttributes().foreground)
    }

    @Test
    fun setStyles() {
        val buf = TerminalBuffer(80, 24)
        buf.setStyles(setOf(TextStyle.BOLD, TextStyle.ITALIC))
        assertEquals(setOf(TextStyle.BOLD, TextStyle.ITALIC), buf.getAttributes().styles)
    }

    @Test
    fun setAttributes() {
        val buf = TerminalBuffer(80, 24)
        val attrs = TextAttributes(
            foreground = TerminalColor.Ansi(TerminalColor.Standard.GREEN),
            background = TerminalColor.Ansi(TerminalColor.Standard.BLACK),
            styles = setOf(TextStyle.UNDERLINE)
        )
        buf.setAttributes(attrs)
        assertEquals(attrs, buf.getAttributes())
    }

    @Test
    fun resetAttributes() {
        val buf = TerminalBuffer(80, 24)
        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
        buf.setStyles(setOf(TextStyle.BOLD))
        buf.resetAttributes()
        assertEquals(TextAttributes.DEFAULT, buf.getAttributes())
    }

    @Test
    fun attributesAppliedToWrittenCells() {
        val buf = TerminalBuffer(80, 24)
        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
        buf.setStyles(setOf(TextStyle.BOLD))
        buf.writeText("Hi")

        val expectedAttrs = TextAttributes(
            foreground = TerminalColor.Ansi(TerminalColor.Standard.RED),
            styles = setOf(TextStyle.BOLD)
        )
        assertEquals(expectedAttrs, buf.getAttributesAt(0, 0))
        assertEquals(expectedAttrs, buf.getAttributesAt(1, 0))
        // Cell not written — still default
        assertEquals(TextAttributes.DEFAULT, buf.getAttributesAt(2, 0))
    }

    @Test
    fun differentAttributesPerSegment() {
        val buf = TerminalBuffer(80, 24)

        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
        buf.writeText("AB")

        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.BLUE))
        buf.writeText("CD")

        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.RED), buf.getAttributesAt(0, 0).foreground)
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.RED), buf.getAttributesAt(1, 0).foreground)
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.BLUE), buf.getAttributesAt(2, 0).foreground)
        assertEquals(TerminalColor.Ansi(TerminalColor.Standard.BLUE), buf.getAttributesAt(3, 0).foreground)
    }

    @Test
    fun fillLineAppliesAttributes() {
        val buf = TerminalBuffer(10, 5)
        buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.GREEN))
        buf.fillLine("X")

        for (col in 0 until 10) {
            assertEquals(TerminalColor.Ansi(TerminalColor.Standard.GREEN), buf.getAttributesAt(col, 0).foreground)
        }
    }
}
