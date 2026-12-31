package com.kernoeb.fff3.protocol

import com.kernoeb.fff3.data.LedState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrionesEncoderTest {

    @Test
    fun brightnessScalesTheLastColor() {
        val encoder = TrionesEncoder()
        assertEquals(listOf("56 ff 80 00 00 f0 aa"), encoder.frames(Command.Color(Rgb.of(0xFF, 0x80, 0x00))))
        assertEquals(listOf("56 7f 40 00 00 f0 aa"), encoder.frames(Command.Brightness(50)))
        assertEquals(listOf("56 00 00 00 00 f0 aa"), encoder.frames(Command.Brightness(0)))
        // Brightness persists across colour changes, so restoring 100 brings back the full colour.
        assertEquals(listOf("56 00 00 00 00 f0 aa"), encoder.frames(Command.Color(Rgb.of(0xFF, 0x80, 0x00))))
        assertEquals(listOf("56 ff 80 00 00 f0 aa"), encoder.frames(Command.Brightness(100)))
    }

    @Test
    fun speedUsesTheLastEffectMode() {
        val encoder = TrionesEncoder()
        assertEquals(listOf("bb 2a 10 44"), encoder.frames(Command.Effect(0x2A)))
        assertEquals(listOf("bb 2a 01 44"), encoder.frames(Command.Speed(100)))
        assertEquals(listOf("bb 38 1f 44"), encoder.frames(Command.Effect(0x38, speed = 0)))
        assertEquals(listOf("bb 38 10 44"), encoder.frames(Command.Speed(50)))
    }

    @Test
    fun unsupportedCommandsKeepState() {
        val encoder = TrionesEncoder()
        encoder.encode(Command.Color(Rgb.of(0xFF, 0x00, 0x00)))
        encoder.encode(Command.Brightness(40))
        assertTrue(encoder.encode(Command.MicEnabled(true)).isEmpty())
        assertEquals(listOf("56 66 00 00 00 f0 aa"), encoder.frames(Command.Brightness(40)))
    }

    @Test
    fun seedsColourAndBrightnessFromTheSavedState() {
        val encoder = TrionesEncoder { LedState(color = Rgb.of(0x00, 0xFF, 0x00), brightness = 50) }
        assertEquals(listOf("56 00 7f 00 00 f0 aa"), encoder.frames(Command.Brightness(50)))
        assertEquals(listOf("56 00 ff 00 00 f0 aa"), encoder.frames(Command.Brightness(100)))
    }

    @Test
    fun waitsForTheSavedStateBeforeSeeding() {
        var saved: LedState? = null
        val encoder = TrionesEncoder { saved }
        assertEquals(listOf("56 ff ff ff 00 f0 aa"), encoder.frames(Command.Brightness(100)))
        saved = LedState(color = Rgb.of(0xFF, 0x00, 0x00), brightness = 40)
        assertEquals(listOf("56 66 00 00 00 f0 aa"), encoder.frames(Command.Brightness(40)))
    }

    private fun TrionesEncoder.frames(command: Command): List<String> =
        encode(command).map { frame -> frame.joinToString(" ") { "%02x".format(it.toInt() and 0xFF) } }
}
