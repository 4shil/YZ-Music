package com.music.bitchord.playback.smart

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CamelotHarmonicsTest {

    @Test
    fun `maps major and minor keys to standard Camelot notation`() {
        assertEquals("8B", CamelotHarmonics.toCamelot("C major"))
        assertEquals("8A", CamelotHarmonics.toCamelot("A minor"))
        assertEquals("4A", CamelotHarmonics.toCamelot("F minor"))
        assertEquals("9B", CamelotHarmonics.toCamelot("G major"))
        assertEquals("11A", CamelotHarmonics.toCamelot("F# minor"))
        assertEquals("11A", CamelotHarmonics.toCamelot("G♭ minor"))
    }

    @Test
    fun `returns null for invalid or blank keys`() {
        assertNull(CamelotHarmonics.toCamelot(""))
        assertNull(CamelotHarmonics.toCamelot("   "))
        assertNull(CamelotHarmonics.toCamelot("H major"))
    }

    @Test
    fun `describes identical relative parallel and adjacent harmonic matches`() {
        assertTrue(CamelotHarmonics.describeHarmonicMatch("A minor", "A minor").contains("Identical"))
        assertTrue(CamelotHarmonics.describeHarmonicMatch("C major", "A minor").contains("Relative"))
        assertTrue(CamelotHarmonics.describeHarmonicMatch("C major", "C minor").contains("Parallel"))
        assertTrue(CamelotHarmonics.describeHarmonicMatch("A minor", "E minor").contains("+1 Energy"))
    }

    @Test
    fun `calculates pitch shift only within 1 to 2 semitones of same mode`() {
        val (semitones, factor) = CamelotHarmonics.calculateKeyShift("D minor", "C minor")
        assertEquals(2, semitones)
        assertTrue(abs(factor - 1.122462) < 0.001)

        val (none, unity) = CamelotHarmonics.calculateKeyShift("C major", "G major")
        assertEquals(0, none)
        assertEquals(1.0, unity)
    }
}
