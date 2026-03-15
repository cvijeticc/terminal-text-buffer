package terminalbuffer

data class CharacterCell(
    val character: String = " ",
    val width: Int = 1,
    val attributes: TextAttributes = TextAttributes.DEFAULT
) {
    companion object {
        val EMPTY = CharacterCell()
        val WIDE_PLACEHOLDER = CharacterCell(character = "", width = 0)
    }
}
