package terminalbuffer

class TerminalLine(width: Int) {

    internal val cells: Array<CharacterCell> = Array(width) { CharacterCell.EMPTY }

    var isWrapped: Boolean = false

    val length: Int get() = cells.size

    fun getCell(column: Int): CharacterCell {
        require(column in cells.indices) { "Column $column out of range [0, ${cells.size})" }
        return cells[column]
    }

    fun setCell(column: Int, cell: CharacterCell) {
        require(column in cells.indices) { "Column $column out of range [0, ${cells.size})" }
        cells[column] = cell
    }

    fun clear(attributes: TextAttributes = TextAttributes.DEFAULT) {
        for (i in cells.indices) {
            cells[i] = CharacterCell(character = " ", width = 1, attributes = attributes)
        }
        isWrapped = false
    }

    fun fillWith(char: String, charWidth: Int, attributes: TextAttributes) {
        var col = 0
        while (col < cells.size) {
            if (charWidth == 2 && col + 1 < cells.size) {
                cells[col] = CharacterCell(character = char, width = 2, attributes = attributes)
                cells[col + 1] = CharacterCell.WIDE_PLACEHOLDER.copy(attributes = attributes)
                col += 2
            } else if (charWidth == 1) {
                cells[col] = CharacterCell(character = char, width = 1, attributes = attributes)
                col += 1
            } else {
                cells[col] = CharacterCell(character = " ", width = 1, attributes = attributes)
                col += 1
            }
        }
    }

    fun toText(): String {
        val sb = StringBuilder()
        for (cell in cells) {
            if (cell.width > 0) {
                sb.append(cell.character)
            }
        }
        return sb.toString().trimEnd()
    }

    fun contentLength(): Int {
        var last = cells.size - 1
        while (last >= 0 && cells[last].character == " " && cells[last].width == 1) {
            last--
        }
        return last + 1
    }

    fun resize(newWidth: Int): TerminalLine {
        val newLine = TerminalLine(newWidth)
        val copyLen = minOf(cells.size, newWidth)
        for (i in 0 until copyLen) {
            newLine.cells[i] = cells[i]
        }
        // Handle wide character split at boundary
        if (copyLen in 1 until cells.size) {
            val lastCopied = newLine.cells[copyLen - 1]
            if (lastCopied.width == 0) {
                // Placeholder without its primary — replace with space
                newLine.cells[copyLen - 1] = CharacterCell.EMPTY
            } else if (lastCopied.width == 2) {
                // Primary wide char whose placeholder was cut off — replace with space
                newLine.cells[copyLen - 1] = CharacterCell.EMPTY
            }
        }
        newLine.isWrapped = this.isWrapped
        return newLine
    }
}
