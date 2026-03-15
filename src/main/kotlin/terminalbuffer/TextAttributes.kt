package terminalbuffer

data class TextAttributes(
    val foreground: TerminalColor = TerminalColor.Default,
    val background: TerminalColor = TerminalColor.Default,
    val styles: Set<TextStyle> = emptySet()
) {
    companion object {
        val DEFAULT = TextAttributes()
    }
}
