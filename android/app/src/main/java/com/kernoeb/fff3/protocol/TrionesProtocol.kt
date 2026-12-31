package com.kernoeb.fff3.protocol

import java.time.LocalDate
import java.util.UUID

/**
 * Triones / HappyLighting / Consmart family (Triones-, Dream~, QLAMP, ...).
 *
 * Commands are short, unencrypted frames written to service `0xFFD5`, characteristic `0xFFD9`.
 * Brightness is baked into the colour frame and effect speed into the mode frame; [LedConnection]
 * keeps the last colour/brightness/mode so the UI's separate controls produce the right frames.
 *
 * Decompiled from HappyLighting-GP-1.6.49.apk (`com.qh.blelight.MyBluetoothGatt`).
 */
object TrionesProtocol : LedProtocol {

    override val gatt: GattProfile = GattProfile(
        service = UUID.fromString("0000ffd5-0000-1000-8000-00805f9b34fb"),
        writeCharacteristic = UUID.fromString("0000ffd9-0000-1000-8000-00805f9b34fb"),
        writeWithoutResponse = true,
    )

    const val DEFAULT_MODE = 0x25
    const val DEFAULT_SPEED_PERCENT = 50

    override fun encode(command: Command): List<ByteArray> = when (command) {
        is Command.Power -> listOf(power(command.on))
        is Command.Color -> listOf(color(command.rgb))
        is Command.Brightness -> listOf(color(Rgb.White, command.percent))
        is Command.Effect -> listOfNotNull(effect(command.id, command.speed))
        is Command.Speed -> listOf(speed(command.percent))
        is Command.ClockSync -> listOf(clockSync(command))
        else -> emptyList()
    }

    fun power(on: Boolean): ByteArray =
        bytesOf(0xCC, if (on) 0x23 else 0x24, 0x33)

    /** Static RGB, scaled by [percent] 0..100. Byte 5 = 0xF0 selects the RGB channels. */
    fun color(rgb: Rgb, percent: Int = 100): ByteArray {
        val brightness = percent.coerceIn(0, 100)
        return bytesOf(
            0x56,
            (rgb.red * brightness) / 100,
            (rgb.green * brightness) / 100,
            (rgb.blue * brightness) / 100,
            0x00,
            0xF0,
            0xAA,
        )
    }

    /** Dedicated warm-white channel on RGBW strips, 0..100 brightness. Byte 5 = 0x0F selects white. */
    fun white(percent: Int = 100): ByteArray =
        bytesOf(0x56, 0x00, 0x00, 0x00, (percent.coerceIn(0, 100) * 255) / 100, 0x0F, 0xAA)

    /** One built-in effect, with speed folded into the same frame. Null outside the catalogue. */
    fun effect(id: Int, speedPercent: Int? = null): ByteArray? {
        if (id !in 0x25..0x38) return null
        return bytesOf(0xBB, id, speedByte(speedPercent ?: DEFAULT_SPEED_PERCENT), 0x44)
    }

    /** Changes the speed of the current [mode], 0..100 percent -> strip byte 1..31 (1 fast, 31 slow). */
    fun speed(percent: Int, mode: Int = DEFAULT_MODE): ByteArray =
        bytesOf(0xBB, mode, speedByte(percent), 0x44)

    /** Maps 0..100 percent to the strip's 1..31 speed byte, with 50 -> 16 (the vendor's default). */
    fun speedByte(percent: Int): Int =
        (31 - ((percent.coerceIn(0, 100) * 30 + 50) / 100)).coerceIn(1, 31)

    /** Sets the controller clock so its built-in timers fire on time. */
    fun clockSync(clock: Command.ClockSync): ByteArray {
        val today = LocalDate.now()
        return bytesOf(
            0x10, 0x14,
            today.year % 100, today.monthValue, today.dayOfMonth,
            clock.hour.coerceIn(0, 23), clock.minute.coerceIn(0, 59), clock.second.coerceIn(0, 59),
            clock.dayOfWeek.value, // 1 = Monday .. 7 = Sunday, same as the vendor app
            0x20, 0x01, // 24-hour clock
        )
    }
}
