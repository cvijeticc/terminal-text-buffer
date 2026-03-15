package terminalbuffer

object UnicodeWidth {

    fun wcwidth(codePoint: Int): Int {
        if (codePoint == 0) return 0
        if (codePoint < 32 || codePoint in 0x7F..0x9F) return -1
        if (isCombining(codePoint)) return 0
        if (isWide(codePoint)) return 2
        return 1
    }

    fun stringWidth(text: String): Int {
        var width = 0
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val w = wcwidth(cp)
            if (w > 0) width += w
            i += Character.charCount(cp)
        }
        return width
    }

    fun charWidth(grapheme: String): Int {
        if (grapheme.isEmpty()) return 0
        val cp = grapheme.codePointAt(0)
        val w = wcwidth(cp)
        return if (w < 0) 1 else w
    }

    private fun isCombining(cp: Int): Boolean {
        return cp in 0x0300..0x036F ||
                cp in 0x0483..0x0489 ||
                cp in 0x0591..0x05BD ||
                cp in 0x05BF..0x05BF ||
                cp in 0x05C1..0x05C2 ||
                cp in 0x05C4..0x05C5 ||
                cp in 0x05C7..0x05C7 ||
                cp in 0x0610..0x061A ||
                cp in 0x064B..0x065F ||
                cp in 0x0670..0x0670 ||
                cp in 0x06D6..0x06DC ||
                cp in 0x06DF..0x06E4 ||
                cp in 0x06E7..0x06E8 ||
                cp in 0x06EA..0x06ED ||
                cp in 0x0711..0x0711 ||
                cp in 0x0730..0x074A ||
                cp in 0x07A6..0x07B0 ||
                cp in 0x0901..0x0903 ||
                cp in 0x093C..0x093C ||
                cp in 0x093E..0x094F ||
                cp in 0x0951..0x0957 ||
                cp in 0x0962..0x0963 ||
                cp in 0x0981..0x0983 ||
                cp in 0x09BC..0x09BC ||
                cp in 0x09BE..0x09C4 ||
                cp in 0x0A01..0x0A03 ||
                cp in 0x0A3C..0x0A3C ||
                cp in 0x0A3E..0x0A42 ||
                cp in 0x0D01..0x0D03 ||
                cp in 0x0D3E..0x0D44 ||
                cp in 0x0E31..0x0E31 ||
                cp in 0x0E34..0x0E3A ||
                cp in 0x0EB1..0x0EB1 ||
                cp in 0x0EB4..0x0EB9 ||
                cp in 0x0EBB..0x0EBC ||
                cp in 0x0EC8..0x0ECD ||
                cp in 0x1DC0..0x1DFF ||
                cp in 0x20D0..0x20FF ||
                cp in 0xFE00..0xFE0F ||
                cp in 0xFE20..0xFE2F ||
                cp in 0x1AB0..0x1AFF ||
                cp in 0xE0100..0xE01EF
    }

    private fun isWide(cp: Int): Boolean {
        return cp in 0x1100..0x115F ||
                cp in 0x231A..0x231B ||
                cp in 0x2329..0x232A ||
                cp in 0x23E9..0x23F3 ||
                cp in 0x23F8..0x23FA ||
                cp in 0x25FD..0x25FE ||
                cp in 0x2614..0x2615 ||
                cp in 0x2648..0x2653 ||
                cp in 0x267F..0x267F ||
                cp in 0x2693..0x2693 ||
                cp in 0x26A1..0x26A1 ||
                cp in 0x26AA..0x26AB ||
                cp in 0x26BD..0x26BE ||
                cp in 0x26C4..0x26C5 ||
                cp in 0x26CE..0x26CE ||
                cp in 0x26D4..0x26D4 ||
                cp in 0x26EA..0x26EA ||
                cp in 0x26F2..0x26F3 ||
                cp in 0x26F5..0x26F5 ||
                cp in 0x26FA..0x26FA ||
                cp in 0x26FD..0x26FD ||
                cp in 0x2702..0x2702 ||
                cp in 0x2705..0x2705 ||
                cp in 0x2728..0x2728 ||
                cp in 0x274C..0x274C ||
                cp in 0x274E..0x274E ||
                cp in 0x2753..0x2755 ||
                cp in 0x2757..0x2757 ||
                cp in 0x2795..0x2797 ||
                cp in 0x27A1..0x27A1 ||
                cp in 0x27B0..0x27B0 ||
                cp in 0x2934..0x2935 ||
                cp in 0x2B05..0x2B07 ||
                cp in 0x2B1B..0x2B1C ||
                cp in 0x2B50..0x2B50 ||
                cp in 0x2B55..0x2B55 ||
                cp in 0x2E80..0x2FFF ||
                cp in 0x3000..0x303E ||
                cp in 0x3041..0x33BF ||
                cp in 0x33C0..0x33FF ||
                cp in 0x3400..0x4DBF ||
                cp in 0x4E00..0x9FFF ||
                cp in 0xA000..0xA4CF ||
                cp in 0xA960..0xA97F ||
                cp in 0xAC00..0xD7A3 ||
                cp in 0xF900..0xFAFF ||
                cp in 0xFE10..0xFE19 ||
                cp in 0xFE30..0xFE6F ||
                cp in 0xFF01..0xFF60 ||
                cp in 0xFFE0..0xFFE6 ||
                cp in 0x1F004..0x1F004 ||
                cp in 0x1F0CF..0x1F0CF ||
                cp in 0x1F18E..0x1F18E ||
                cp in 0x1F191..0x1F19A ||
                cp in 0x1F1E0..0x1F1FF ||
                cp in 0x1F200..0x1F202 ||
                cp in 0x1F210..0x1F23B ||
                cp in 0x1F240..0x1F248 ||
                cp in 0x1F250..0x1F251 ||
                cp in 0x1F300..0x1F64F ||
                cp in 0x1F680..0x1F6FF ||
                cp in 0x1F900..0x1F9FF ||
                cp in 0x1FA00..0x1FA6F ||
                cp in 0x1FA70..0x1FAFF ||
                cp in 0x20000..0x2FFFD ||
                cp in 0x30000..0x3FFFD
    }
}
