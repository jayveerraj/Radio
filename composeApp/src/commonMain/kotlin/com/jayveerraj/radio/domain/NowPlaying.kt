package com.jayveerraj.radio.domain

/**
 * Turns the "now playing" text sent by a stream into something worth showing, or null.
 * Some stations repeat their own name before the song ("Station, City - Song"), so that
 * prefix is removed.
 */
fun cleanNowPlaying(raw: String?, stationName: String): String? {
    var text = raw?.trim().orEmpty()
    val separator = text.indexOf(" - ")
    if (separator > 0 && text.substring(0, separator).contains(stationName, ignoreCase = true)) {
        text = text.substring(separator + 3).trim()
    }
    if (text.none { it.isLetterOrDigit() }) return null
    if (text.equals(stationName, ignoreCase = true)) return null
    return text
}
