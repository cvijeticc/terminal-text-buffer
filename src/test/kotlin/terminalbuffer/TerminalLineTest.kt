package terminalbuffer

import kotlin.test.*

class TerminalLineTest {

    @Test
    fun newLineIsEmpty() {
        val line = TerminalLine(10)
        for (i in 0 until 10) {
            assertEquals(CharacterCell.EMPTY, line.getCell(i))
        }
    }

    @Test
    fun lengthMatchesWidth() {
        val line = TerminalLine(80)
        assertEquals(80, line.length)
    }

    @Test
    fun setCellGetCellRoundTrip() {
        val line = TerminalLine(10)
        val cell = CharacterCell("A", 1, TextAttributes.DEFAULT)
        line.setCell(3, cell)
        assertEquals(cell, line.getCell(3))
    }

    @Test
    fun setCellOutOfBoundsThrows() {
        val line = TerminalLine(5)
        assertFailsWith<IllegalArgumentException> { line.setCell(5, CharacterCell.EMPTY) }
        assertFailsWith<IllegalArgumentException> { line.setCell(-1, CharacterCell.EMPTY) }
    }

    @Test
    fun getCellOutOfBoundsThrows() {
        val line = TerminalLine(5)
        assertFailsWith<IllegalArgumentException> { line.getCell(5) }
        assertFailsWith<IllegalArgumentException> { line.getCell(-1) }
    }

    @Test
    fun clearResetsAllCells() {
        val line = TerminalLine(5)
        line.setCell(0, CharacterCell("X", 1))
        line.setCell(1, CharacterCell("Y", 1))
        line.isWrapped = true

        line.clear()

        for (i in 0 until 5) {
            assertEquals(" ", line.getCell(i).character)
            assertEquals(1, line.getCell(i).width)
            assertEquals(TextAttributes.DEFAULT, line.getCell(i).attributes)
        }
        assertFalse(line.isWrapped)
    }

    @Test
    fun clearWithAttributes() {
        val line = TerminalLine(3)
        val attrs = TextAttributes(foreground = TerminalColor.Ansi(TerminalColor.Standard.RED))
        line.clear(attrs)

        for (i in 0 until 3) {
            assertEquals(attrs, line.getCell(i).attributes)
        }
    }

    @Test
    fun fillWithNarrowChar() {
        val line = TerminalLine(5)
        line.fillWith("X", 1, TextAttributes.DEFAULT)

        for (i in 0 until 5) {
            assertEquals("X", line.getCell(i).character)
            assertEquals(1, line.getCell(i).width)
        }
    }

    @Test
    fun fillWithWideChar() {
        val line = TerminalLine(6)
        line.fillWith("\u4e00", 2, TextAttributes.DEFAULT)

        // Should be: wide, placeholder, wide, placeholder, wide, placeholder
        assertEquals("\u4e00", line.getCell(0).character)
        assertEquals(2, line.getCell(0).width)
        assertEquals(0, line.getCell(1).width)
        assertEquals("\u4e00", line.getCell(2).character)
        assertEquals(2, line.getCell(2).width)
        assertEquals(0, line.getCell(3).width)
        assertEquals("\u4e00", line.getCell(4).character)
        assertEquals(2, line.getCell(4).width)
        assertEquals(0, line.getCell(5).width)
    }

    @Test
    fun fillWithWideCharOddWidth() {
        val line = TerminalLine(5)
        line.fillWith("\u4e00", 2, TextAttributes.DEFAULT)

        // Positions 0-1: wide pair, 2-3: wide pair, 4: space (doesn't fit)
        assertEquals(2, line.getCell(0).width)
        assertEquals(0, line.getCell(1).width)
        assertEquals(2, line.getCell(2).width)
        assertEquals(0, line.getCell(3).width)
        assertEquals(" ", line.getCell(4).character)
        assertEquals(1, line.getCell(4).width)
    }

    @Test
    fun toTextSkipsPlaceholders() {
        val line = TerminalLine(6)
        line.setCell(0, CharacterCell("H", 1))
        line.setCell(1, CharacterCell("i", 1))
        line.setCell(2, CharacterCell("\u4e00", 2))
        line.setCell(3, CharacterCell.WIDE_PLACEHOLDER)

        assertEquals("Hi\u4e00", line.toText())
    }

    @Test
    fun toTextTrimsTrailingSpaces() {
        val line = TerminalLine(10)
        line.setCell(0, CharacterCell("A", 1))
        line.setCell(1, CharacterCell("B", 1))

        assertEquals("AB", line.toText())
    }

    @Test
    fun toTextEmptyLine() {
        val line = TerminalLine(5)
        assertEquals("", line.toText())
    }

    @Test
    fun contentLengthWithContent() {
        val line = TerminalLine(10)
        line.setCell(0, CharacterCell("A", 1))
        line.setCell(1, CharacterCell("B", 1))
        line.setCell(2, CharacterCell("C", 1))

        assertEquals(3, line.contentLength())
    }

    @Test
    fun contentLengthEmptyLine() {
        val line = TerminalLine(5)
        assertEquals(0, line.contentLength())
    }

    @Test
    fun contentLengthWithWideChar() {
        val line = TerminalLine(10)
        line.setCell(0, CharacterCell("A", 1))
        line.setCell(1, CharacterCell("\u4e00", 2))
        line.setCell(2, CharacterCell.WIDE_PLACEHOLDER)

        assertEquals(3, line.contentLength())
    }

    @Test
    fun isWrappedDefaultFalse() {
        val line = TerminalLine(5)
        assertFalse(line.isWrapped)
    }

    @Test
    fun resizeSmallerTruncates() {
        val line = TerminalLine(5)
        line.setCell(0, CharacterCell("A", 1))
        line.setCell(1, CharacterCell("B", 1))
        line.setCell(2, CharacterCell("C", 1))
        line.setCell(3, CharacterCell("D", 1))
        line.setCell(4, CharacterCell("E", 1))

        val resized = line.resize(3)
        assertEquals(3, resized.length)
        assertEquals("A", resized.getCell(0).character)
        assertEquals("B", resized.getCell(1).character)
        assertEquals("C", resized.getCell(2).character)
    }

    @Test
    fun resizeLargerPads() {
        val line = TerminalLine(3)
        line.setCell(0, CharacterCell("A", 1))

        val resized = line.resize(5)
        assertEquals(5, resized.length)
        assertEquals("A", resized.getCell(0).character)
        assertEquals(CharacterCell.EMPTY, resized.getCell(3))
        assertEquals(CharacterCell.EMPTY, resized.getCell(4))
    }

    @Test
    fun resizePreservesWrappedFlag() {
        val line = TerminalLine(5)
        line.isWrapped = true

        val resized = line.resize(3)
        assertTrue(resized.isWrapped)
    }

    @Test
    fun resizeSplitsWideCharAtBoundary() {
        val line = TerminalLine(4)
        line.setCell(0, CharacterCell("A", 1))
        line.setCell(1, CharacterCell("\u4e00", 2))
        line.setCell(2, CharacterCell.WIDE_PLACEHOLDER)
        line.setCell(3, CharacterCell("B", 1))

        // Resize to 2: cuts off the wide char's placeholder
        val resized = line.resize(2)
        assertEquals("A", resized.getCell(0).character)
        // Wide char at col 1 lost its placeholder — should become space
        assertEquals(CharacterCell.EMPTY, resized.getCell(1))
    }
}
