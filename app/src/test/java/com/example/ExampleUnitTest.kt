package com.example

import com.example.morse.MorseEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testMorseEncoding_SOS() {
        val encoded = MorseEngine.textToMorse("SOS")
        assertEquals("... --- ...", encoded)
    }

    @Test
    fun testMorseDecoding_SOS() {
        val decoded = MorseEngine.morseToText("... --- ...")
        assertEquals("SOS", decoded)
    }

    @Test
    fun testMorseEncoding_Sentence() {
        val encoded = MorseEngine.textToMorse("HOLD ON")
        assertEquals(".... --- .-.. -.. / --- -.", encoded)
    }

    @Test
    fun testMorseDecoding_Sentence() {
        val decoded = MorseEngine.morseToText(".... --- .-.. -.. / --- -.")
        assertEquals("HOLD ON", decoded)
    }

    @Test
    fun testTimingCalculation() {
        // At 12 WPM, 1200 / 12 = 100 ms per dit
        val ditMs = MorseEngine.ditDurationMs(12)
        assertEquals(100L, ditMs)
        // Dah = 3 dits = 300 ms
        val dahMs = MorseEngine.dahDurationMs(12)
        assertEquals(300L, dahMs)
    }
}
