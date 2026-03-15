package terminalbuffer

class TerminalBuffer(
    initialWidth: Int,
    initialHeight: Int,
    val maxScrollback: Int = 1000
) {
    var width: Int = initialWidth
        private set

    var height: Int = initialHeight
        private set

    private val lines: ArrayDeque<TerminalLine> = ArrayDeque<TerminalLine>().apply {
        repeat(initialHeight) { addLast(TerminalLine(initialWidth)) }
    }

    private var cursorCol: Int = 0
    private var cursorRow: Int = 0
    private var currentAttributes: TextAttributes = TextAttributes.DEFAULT

    private fun scrollbackSize(): Int = lines.size - height

    private fun screenLine(row: Int): TerminalLine {
        require(row in 0 until height) { "Screen row $row out of range [0, $height)" }
        return lines[scrollbackSize() + row]
    }

    private fun absoluteLine(absoluteRow: Int): TerminalLine {
        require(absoluteRow in 0 until lines.size) { "Absolute row $absoluteRow out of range [0, ${lines.size})" }
        return lines[absoluteRow]
    }

    // ===== ATTRIBUTES =====

    fun setForeground(color: TerminalColor) {
        currentAttributes = currentAttributes.copy(foreground = color)
    }

    fun setBackground(color: TerminalColor) {
        currentAttributes = currentAttributes.copy(background = color)
    }

    fun setStyles(styles: Set<TextStyle>) {
        currentAttributes = currentAttributes.copy(styles = styles)
    }

    fun setAttributes(attributes: TextAttributes) {
        currentAttributes = attributes
    }

    fun getAttributes(): TextAttributes = currentAttributes

    fun resetAttributes() {
        currentAttributes = TextAttributes.DEFAULT
    }

    // ===== CURSOR =====

    fun getCursorPosition(): CursorPosition = CursorPosition(cursorCol, cursorRow)

    fun setCursorPosition(column: Int, row: Int) {
        cursorCol = column.coerceIn(0, width - 1)
        cursorRow = row.coerceIn(0, height - 1)
    }

    fun moveCursorUp(n: Int = 1) {
        cursorRow = (cursorRow - n).coerceAtLeast(0)
    }

    fun moveCursorDown(n: Int = 1) {
        cursorRow = (cursorRow + n).coerceAtMost(height - 1)
    }

    fun moveCursorLeft(n: Int = 1) {
        cursorCol = (cursorCol - n).coerceAtLeast(0)
    }

    fun moveCursorRight(n: Int = 1) {
        cursorCol = (cursorCol + n).coerceAtMost(width - 1)
    }

    // ===== EDITING (cursor + attributes dependent) =====

    fun writeText(text: String) {
        val line = screenLine(cursorRow)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val grapheme = String(Character.toChars(cp))
            val charWidth = UnicodeWidth.charWidth(grapheme)

            if (charWidth == 0) {
                // Combining character: attach to previous cell
                if (cursorCol > 0) {
                    val prevCell = line.getCell(cursorCol - 1)
                    line.setCell(cursorCol - 1, prevCell.copy(character = prevCell.character + grapheme))
                }
                i += Character.charCount(cp)
                continue
            }

            if (charWidth == 2) {
                if (cursorCol + 1 >= width) {
                    // Wide char doesn't fit — fill with space at edge
                    if (cursorCol < width) {
                        cleanupWideCharAt(line, cursorCol)
                        line.setCell(cursorCol, CharacterCell(" ", 1, currentAttributes))
                    }
                    i += Character.charCount(cp)
                    continue
                }
                cleanupWideCharAt(line, cursorCol)
                cleanupWideCharAt(line, cursorCol + 1)
                line.setCell(cursorCol, CharacterCell(grapheme, 2, currentAttributes))
                line.setCell(cursorCol + 1, CharacterCell.WIDE_PLACEHOLDER.copy(attributes = currentAttributes))
                cursorCol += 2
            } else {
                if (cursorCol >= width) {
                    break
                }
                cleanupWideCharAt(line, cursorCol)
                line.setCell(cursorCol, CharacterCell(grapheme, 1, currentAttributes))
                cursorCol += 1
            }

            i += Character.charCount(cp)
        }
        cursorCol = cursorCol.coerceAtMost(width - 1)
    }

    fun insertText(text: String) {
        // Phase 1: Build cells to insert
        val insertCells = mutableListOf<CharacterCell>()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val grapheme = String(Character.toChars(cp))
            val charWidth = UnicodeWidth.charWidth(grapheme)

            if (charWidth == 0) {
                if (insertCells.isNotEmpty()) {
                    val last = insertCells.removeLast()
                    insertCells.add(last.copy(character = last.character + grapheme))
                }
                i += Character.charCount(cp)
                continue
            }

            if (charWidth == 2) {
                insertCells.add(CharacterCell(grapheme, 2, currentAttributes))
                insertCells.add(CharacterCell.WIDE_PLACEHOLDER.copy(attributes = currentAttributes))
            } else {
                insertCells.add(CharacterCell(grapheme, 1, currentAttributes))
            }
            i += Character.charCount(cp)
        }

        if (insertCells.isEmpty()) return

        // Phase 2: Get existing tail from cursor position
        val line = screenLine(cursorRow)
        val existingTail = mutableListOf<CharacterCell>()
        for (col in cursorCol until width) {
            existingTail.add(line.getCell(col))
        }
        // Trim trailing empty cells
        while (existingTail.isNotEmpty() && existingTail.last() == CharacterCell.EMPTY) {
            existingTail.removeLast()
        }

        // Phase 3: Combine inserted cells + existing tail
        val combined = insertCells + existingTail
        val insertedCount = insertCells.size

        // Phase 4: Place back, wrapping as needed
        var dstRow = cursorRow
        var dstCol = cursorCol
        var cellIndex = 0
        var cursorSet = false

        while (cellIndex < combined.size) {
            val dstLine = screenLine(dstRow)

            while (dstCol < width && cellIndex < combined.size) {
                val cell = combined[cellIndex]
                if (cell.width == 2 && dstCol + 1 >= width) {
                    // Wide char doesn't fit at end — place space and wrap
                    dstLine.setCell(dstCol, CharacterCell(" ", 1, currentAttributes))
                    dstCol = width
                    break
                }
                dstLine.setCell(dstCol, cell)
                dstCol += 1
                cellIndex += 1

                // Track cursor: should be right after inserted text
                if (!cursorSet && cellIndex == insertedCount) {
                    cursorCol = dstCol.coerceAtMost(width - 1)
                    cursorRow = dstRow
                    cursorSet = true
                }
            }

            if (cellIndex < combined.size) {
                // Wrap to next line
                dstLine.isWrapped = true
                dstRow += 1
                dstCol = 0

                if (dstRow >= height) {
                    scrollUp()
                    dstRow = height - 1
                    if (cursorSet) {
                        cursorRow = (cursorRow - 1).coerceAtLeast(0)
                    }
                }
                // Clear destination line for overflow
                screenLine(dstRow).clear()
            }
        }

        if (!cursorSet) {
            cursorCol = dstCol.coerceIn(0, width - 1)
            cursorRow = dstRow.coerceIn(0, height - 1)
        }
    }

    fun fillLine(char: String? = null) {
        val line = screenLine(cursorRow)
        if (char.isNullOrEmpty()) {
            line.clear(currentAttributes)
        } else {
            val charWidth = UnicodeWidth.charWidth(char)
            line.fillWith(char, charWidth, currentAttributes)
        }
    }

    // ===== OPERATIONS (cursor/attributes independent) =====

    fun insertLineAtBottom() {
        scrollUp()
    }

    fun clearScreen() {
        for (row in 0 until height) {
            screenLine(row).clear()
        }
        cursorCol = 0
        cursorRow = 0
    }

    fun clearAll() {
        lines.clear()
        repeat(height) { lines.addLast(TerminalLine(width)) }
        cursorCol = 0
        cursorRow = 0
    }

    // ===== CONTENT ACCESS =====

    fun getCharAt(column: Int, row: Int): String {
        val line = screenLine(row)
        val cell = line.getCell(column)
        if (cell.width == 0 && column > 0) {
            return line.getCell(column - 1).character
        }
        return cell.character
    }

    fun getCharAtAbsolute(column: Int, absoluteRow: Int): String {
        val line = absoluteLine(absoluteRow)
        val cell = line.getCell(column)
        if (cell.width == 0 && column > 0) {
            return line.getCell(column - 1).character
        }
        return cell.character
    }

    fun getAttributesAt(column: Int, row: Int): TextAttributes {
        return screenLine(row).getCell(column).attributes
    }

    fun getAttributesAtAbsolute(column: Int, absoluteRow: Int): TextAttributes {
        return absoluteLine(absoluteRow).getCell(column).attributes
    }

    fun getLine(row: Int): String {
        return screenLine(row).toText()
    }

    fun getLineAbsolute(absoluteRow: Int): String {
        return absoluteLine(absoluteRow).toText()
    }

    fun getScreenContent(): String {
        return (0 until height).joinToString("\n") { getLine(it) }
    }

    fun getFullContent(): String {
        return (0 until lines.size).joinToString("\n") { getLineAbsolute(it) }
    }

    fun getScrollbackSize(): Int = scrollbackSize()

    fun getTotalLineCount(): Int = lines.size

    // ===== BONUS: RESIZE =====

    fun resize(newWidth: Int, newHeight: Int) {
        if (newWidth == width && newHeight == height) return

        // Phase 1: Collect logical lines by joining wrapped sequences
        val logicalLines = mutableListOf<List<CharacterCell>>()
        var idx = 0
        while (idx < lines.size) {
            val cells = mutableListOf<CharacterCell>()
            cells.addAll(lines[idx].cells.toList())

            while (lines[idx].isWrapped && idx + 1 < lines.size) {
                idx++
                cells.addAll(lines[idx].cells.toList())
            }

            // Trim trailing empty cells
            while (cells.isNotEmpty() && cells.last() == CharacterCell.EMPTY) {
                cells.removeLast()
            }

            logicalLines.add(cells)
            idx++
        }

        // Phase 2: Re-wrap each logical line to new width
        val newLines = ArrayDeque<TerminalLine>()
        for (logicalCells in logicalLines) {
            if (logicalCells.isEmpty()) {
                newLines.addLast(TerminalLine(newWidth))
                continue
            }

            var col = 0
            var currentLine = TerminalLine(newWidth)
            var cellIdx = 0

            while (cellIdx < logicalCells.size) {
                val cell = logicalCells[cellIdx]

                if (cell.width == 0) {
                    // Skip placeholders — they'll be recreated
                    cellIdx++
                    continue
                }

                val cellWidth = if (cell.width == 2) 2 else 1

                if (col + cellWidth > newWidth) {
                    // Wrap to next line
                    currentLine.isWrapped = true
                    newLines.addLast(currentLine)
                    currentLine = TerminalLine(newWidth)
                    col = 0
                }

                if (cellWidth == 2) {
                    if (col + 2 > newWidth) {
                        // Still doesn't fit (e.g. newWidth == 1)
                        currentLine.setCell(col, CharacterCell.EMPTY)
                        col++
                    } else {
                        currentLine.setCell(col, cell)
                        currentLine.setCell(col + 1, CharacterCell.WIDE_PLACEHOLDER.copy(attributes = cell.attributes))
                        col += 2
                    }
                } else {
                    currentLine.setCell(col, cell)
                    col++
                }

                cellIdx++
            }

            currentLine.isWrapped = false
            newLines.addLast(currentLine)
        }

        // Phase 3: Ensure at least newHeight lines
        while (newLines.size < newHeight) {
            newLines.addLast(TerminalLine(newWidth))
        }

        // Trim excess scrollback
        while (newLines.size - newHeight > maxScrollback) {
            newLines.removeFirst()
        }

        // Phase 4: Update state
        lines.clear()
        lines.addAll(newLines)
        width = newWidth
        height = newHeight

        cursorCol = cursorCol.coerceIn(0, newWidth - 1)
        cursorRow = cursorRow.coerceIn(0, newHeight - 1)
    }

    // ===== PRIVATE HELPERS =====

    private fun scrollUp() {
        lines.addLast(TerminalLine(width))
        while (lines.size - height > maxScrollback) {
            lines.removeFirst()
        }
    }

    private fun cleanupWideCharAt(line: TerminalLine, col: Int) {
        val cell = line.getCell(col)
        if (cell.width == 0 && col > 0) {
            // Placeholder — clear the primary cell to the left
            line.setCell(col - 1, CharacterCell.EMPTY)
        }
        if (cell.width == 2 && col + 1 < line.length) {
            // Primary wide cell — clear the placeholder to the right
            line.setCell(col + 1, CharacterCell.EMPTY)
        }
    }
}
