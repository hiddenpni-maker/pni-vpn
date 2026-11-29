package ir.pnifox.core.model

object CountryFlagHelper {

    private val isoCodeRegex = Regex("""\b([A-Z]{2})\b""")

    fun extractCountryCode(location: String): String? {
        val trimmed = location.trim().uppercase()
        if (trimmed.isBlank()) return null
        return if (trimmed.length == 2 && trimmed.all { it in 'A'..'Z' }) {
            trimmed
        } else {
            isoCodeRegex.find(trimmed)?.groupValues?.getOrNull(1)
        }
    }

    fun flagForLocation(location: String): String {
        val code = extractCountryCode(location) ?: return "🌐"
        return isoToFlagEmoji(code)
    }

    fun formatExitIpPlain(exitIp: String, exitLocation: String): String {
        if (exitIp.isBlank()) return ""
        return if (exitLocation.isNotBlank()) "$exitIp ($exitLocation)" else exitIp
    }

    fun isoToFlagEmoji(iso2: String): String {
        val clean = iso2.trim().uppercase()
        if (clean.length != 2 || !clean.all { it in 'A'..'Z' }) return "🌐"
        val first = 0x1F1E6 + (clean[0].code - 'A'.code)
        val second = 0x1F1E6 + (clean[1].code - 'A'.code)
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    fun formatExitIpWithFlag(exitIp: String, exitLocation: String): String {
        if (exitIp.isBlank()) return ""
        val flag = flagForLocation(exitLocation)
        return if (exitLocation.isNotBlank()) {
            "$flag $exitIp ($exitLocation)"
        } else {
            "$flag $exitIp"
        }
    }
}
