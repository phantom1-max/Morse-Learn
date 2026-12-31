package com.example.morse

/**
 * Core International Morse Code definitions and encoding/decoding utilities.
 */
object MorseEngine {

    val CHAR_TO_MORSE: Map<Char, String> = mapOf(
        // Letters
        'A' to ".-",    'B' to "-...",  'C' to "-.-.",  'D' to "-..",
        'E' to ".",     'F' to "..-.",  'G' to "--.",   'H' to "....",
        'I' to "..",    'J' to ".---",  'K' to "-.-",   'L' to ".-..",
        'M' to "--",    'N' to "-.",    'O' to "---",   'P' to ".--.",
        'Q' to "--.-",  'R' to ".-.",   'S' to "...",   'T' to "-",
        'U' to "..-",   'V' to "...-",  'W' to ".--",   'X' to "-..-",
        'Y' to "-.--",  'Z' to "--..",

        // Numbers
        '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..",
        '9' to "----.", '0' to "-----",

        // Punctuation
        '.' to ".-.-.-", ',' to "--..--", '?' to "..--..", '\'' to ".----.",
        '!' to "-.-.--", '/' to "-..-.",  '(' to "-.--.",  ')' to "-.--.-",
        '&' to ".-...",  ':' to "---...", ';' to "-.-.-.", '=' to "-...-",
        '+' to ".-.-.",  '-' to "-....-", '_' to "..--.-", '"' to ".-..-.",
        '$' to "...-..-",'@' to ".--.-."
    )

    val MORSE_TO_CHAR: Map<String, Char> = CHAR_TO_MORSE.entries.associate { (k, v) -> v to k }

    val PROSIGNS: Map<String, String> = mapOf(
        "SOS" to "...---...",
        "ERROR" to "........",
        "END" to ".-.-.",
        "WAIT" to ".-..."
    )

    /**
     * Converts standard text to Morse code representation.
     * Letters are separated by spaces, words are separated by " / ".
     */
    fun textToMorse(text: String): String {
        return text.uppercase().trim().split(Regex("\\s+")).joinToString(" / ") { word ->
            word.mapNotNull { ch -> CHAR_TO_MORSE[ch] }.joinToString(" ")
        }
    }

    /**
     * Decodes a Morse code string back into readable English text.
     * Expects dits/dahs ('.' and '-') separated by single spaces for letters, and '/' for words.
     */
    fun morseToText(morse: String): String {
        val cleanMorse = morse.trim()
        if (cleanMorse.isEmpty()) return ""

        val words = cleanMorse.split(Regex("\\s*/\\s*"))
        return words.joinToString(" ") { word ->
            val letters = word.trim().split(Regex("\\s+"))
            letters.mapNotNull { code ->
                MORSE_TO_CHAR[code] ?: PROSIGNS.entries.firstOrNull { it.value == code }?.key?.let { "[$it]" }
            }.joinToString("")
        }
    }

    /**
     * Calculates duration in milliseconds for a single "dit" (dot) at a given Words-Per-Minute (WPM).
     * Standard PARIS formula: Dit duration = 1200 / WPM ms.
     */
    fun ditDurationMs(wpm: Int): Long {
        val safeWpm = wpm.coerceIn(5, 45)
        return 1200L / safeWpm
    }

    /**
     * Dah duration: 3 dits.
     */
    fun dahDurationMs(wpm: Int): Long = ditDurationMs(wpm) * 3

    /**
     * Intra-character space (between elements in the same letter): 1 dit.
     */
    fun intraCharSpaceMs(wpm: Int): Long = ditDurationMs(wpm)

    /**
     * Inter-character space (between letters in the same word): 3 dits.
     */
    fun interCharSpaceMs(wpm: Int): Long = ditDurationMs(wpm) * 3

    /**
     * Inter-word space (between words): 7 dits.
     */
    fun interWordSpaceMs(wpm: Int): Long = ditDurationMs(wpm) * 7
}
