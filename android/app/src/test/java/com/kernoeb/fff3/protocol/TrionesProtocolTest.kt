package com.kernoeb.fff3.protocol

import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Expected bytes come from HappyLighting-GP-1.6.49.apk, com.qh.blelight.MyBluetoothGatt. */
class TrionesProtocolTest {

    @Test
    fun gattProfile() {
        assertEquals("0000ffd5-0000-1000-8000-00805f9b34fb", TrionesProtocol.gatt.service.toString())
        assertEquals("0000ffd9-0000-1000-8000-00805f9b34fb", TrionesProtocol.gatt.writeCharacteristic.toString())
        assertTrue(TrionesProtocol.gatt.writeWithoutResponse)
    }

    @Test
    fun power() {
        assertEquals("cc 23 33", frames(TrionesProtocol, Command.Power(true)))
        assertEquals("cc 24 33", frames(TrionesProtocol, Command.Power(false)))
    }

    @Test
    fun colorScalesRgbByBrightness() {
        val orange = Rgb.of(0xFF, 0x80, 0x00)
        assertEquals("56 ff 80 00 00 f0 aa", hex(TrionesProtocol.color(orange)))
        assertEquals("56 7f 40 00 00 f0 aa", hex(TrionesProtocol.color(orange, 50)))
        assertEquals("56 00 00 00 00 f0 aa", hex(TrionesProtocol.color(orange, 0)))
        assertEquals("56 ff 80 00 00 f0 aa", hex(TrionesProtocol.color(orange, 250)))
    }

    @Test
    fun warmWhiteChannel() {
        assertEquals("56 00 00 00 66 0f aa", hex(TrionesProtocol.white(40)))
        assertEquals("56 00 00 00 ff 0f aa", hex(TrionesProtocol.white(100)))
    }

    @Test
    fun effectFoldsSpeedIntoTheModeFrame() {
        assertEquals("bb 25 10 44", frames(TrionesProtocol, Command.Effect(0x25)))
        assertEquals("bb 38 01 44", frames(TrionesProtocol, Command.Effect(0x38, speed = 100)))
        assertEquals("bb 2a 1f 44", frames(TrionesProtocol, Command.Effect(0x2A, speed = 0)))
        assertTrue(TrionesProtocol.encode(Command.Effect(0x24)).isEmpty())
        assertTrue(TrionesProtocol.encode(Command.Effect(0x39)).isEmpty())
    }

    @Test
    fun speedMapsPercentToOneTo31() {
        assertEquals(31, TrionesProtocol.speedByte(0))
        assertEquals(16, TrionesProtocol.speedByte(50))
        assertEquals(1, TrionesProtocol.speedByte(100))
        assertEquals("bb 2b 10 44", hex(TrionesProtocol.speed(50, 0x2B)))
        assertEquals("bb 25 10 44", frames(TrionesProtocol, Command.Speed(50)))
    }

    @Test
    fun clockSyncUsesCurrentDateAndWeekday() {
        val frame = TrionesProtocol.clockSync(Command.ClockSync(20, 30, 5, DayOfWeek.WEDNESDAY))
        assertEquals(11, frame.size)
        assertEquals(listOf(0x10, 0x14), frame.take(2).map { it.toInt() and 0xFF })
        assertEquals(listOf(20, 30, 5, 3), frame.drop(5).take(4).map { it.toInt() and 0xFF })
        assertEquals(listOf(0x20, 0x01), frame.takeLast(2).map { it.toInt() and 0xFF })
    }

    @Test
    fun unsupportedCommandsHaveNoFrame() {
        assertTrue(TrionesProtocol.encode(Command.MicEnabled(true)).isEmpty())
        assertTrue(TrionesProtocol.encode(Command.Scene(1)).isEmpty())
        assertTrue(TrionesProtocol.encode(Command.WireOrder(ChannelOrder.RGB)).isEmpty())
        assertTrue(TrionesProtocol.encode(Command.PixelCount(100)).isEmpty())
        assertTrue(TrionesProtocol.encode(Command.Schedule(ScheduleAction.TurnOn, 0, 0, emptySet())).isEmpty())
    }

    private fun hex(frame: ByteArray): String =
        frame.joinToString(" ") { "%02x".format(it.toInt() and 0xFF) }
}
