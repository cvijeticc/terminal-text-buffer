package terminalbuffer

fun main() {
    // Napravi terminal buffer 40 kolona x 10 redova
    val buf = TerminalBuffer(40, 10)

    println("=== Terminal Buffer Demo ===")
    println("Buffer: ${buf.width}x${buf.height}")
    println()

    // 1. Pisi tekst
    buf.writeText("Hello, Terminal!")
    println("After writeText('Hello, Terminal!'):")
    println("  Line 0: '${buf.getLine(0)}'")
    println("  Cursor: ${buf.getCursorPosition()}")
    println()

    // 2. Pomeri cursor i pisi na drugi red
    buf.setCursorPosition(0, 1)
    buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.RED))
    buf.setStyles(setOf(TextStyle.BOLD))
    buf.writeText("This is RED and BOLD")
    println("After writing styled text on row 1:")
    println("  Line 1: '${buf.getLine(1)}'")
    println("  Attributes at (0,1): ${buf.getAttributesAt(0, 1)}")
    println()

    // 3. Insert mode — gura postojeci tekst udesno
    buf.setCursorPosition(0, 0)
    buf.resetAttributes()
    buf.insertText(">>> ")
    println("After insertText('>>> ') at beginning of row 0:")
    println("  Line 0: '${buf.getLine(0)}'")
    println()

    // 4. Wide characters (CJK)
    buf.setCursorPosition(0, 3)
    buf.writeText("CJK: \u4e16\u754c") // "世界" = "World" in Chinese
    println("After writing CJK characters on row 3:")
    println("  Line 3: '${buf.getLine(3)}'")
    println("  Char at (5,3): '${buf.getCharAt(5, 3)}'  (wide, occupies 2 cells)")
    println("  Char at (6,3): '${buf.getCharAt(6, 3)}'  (placeholder returns same char)")
    println()

    // 5. Fill liniju
    buf.setCursorPosition(0, 5)
    buf.setForeground(TerminalColor.Ansi(TerminalColor.Standard.GREEN))
    buf.fillLine("-")
    println("After fillLine('-') on row 5:")
    println("  Line 5: '${buf.getLine(5)}'")
    println()

    // 6. Scrolling
    println("Before scroll: scrollback=${buf.getScrollbackSize()}")
    buf.insertLineAtBottom()
    buf.insertLineAtBottom()
    println("After 2x insertLineAtBottom: scrollback=${buf.getScrollbackSize()}")
    println()

    // 7. Ceo ekran
    println("=== Screen Content ===")
    println(buf.getScreenContent())
    println("======================")
    println()

    // 8. Resize demo
    println("Resizing from ${buf.width}x${buf.height} to 20x5...")
    buf.resize(20, 5)
    println("After resize: ${buf.width}x${buf.height}")
    println("=== Screen After Resize ===")
    println(buf.getScreenContent())
    println("===========================")
    println()

    // 9. Clear
    buf.clearAll()
    println("After clearAll(): screen='${buf.getScreenContent().replace("\n", "\\n")}'")
    println("Scrollback: ${buf.getScrollbackSize()}")
    println()

    println("Demo complete! All features working.")
}
