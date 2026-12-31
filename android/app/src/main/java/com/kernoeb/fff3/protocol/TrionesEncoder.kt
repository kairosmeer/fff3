package com.kernoeb.fff3.protocol

import com.kernoeb.fff3.data.LedState

/**
 * Stateful wrapper around [TrionesProtocol], one instance per strip connection.
 *
 * Triones has no separate brightness or speed frame: brightness scales the RGB channels of the
 * static colour frame, and speed lives inside the effect frame. This keeps the last colour,
 * brightness and effect mode so fff3's separate brightness and speed controls still work.
 *
 * [saved] gives the strip's last known state, so a restarted app keeps the brightness the strip
 * was left at. It is read until the first command is encoded, because the store may still be loading.
 */
class TrionesEncoder(private val saved: () -> LedState? = { null }) {
    var color: Rgb = Rgb.White
        private set
    var brightness: Int = 100
        private set
    var mode: Int = TrionesCatalog.effects.first().id
        private set
    private var seeded = false

    fun encode(command: Command): List<ByteArray> {
        seedFromSaved()
        return when (command) {
            is Command.Color -> {
                color = command.rgb
                listOf(TrionesProtocol.color(color, brightness))
            }
            is Command.Brightness -> {
                brightness = command.percent.coerceIn(0, 100)
                listOf(TrionesProtocol.color(color, brightness))
            }
            is Command.Effect -> {
                val frame = TrionesProtocol.effect(command.id, command.speed)
                if (frame != null) mode = command.id
                listOfNotNull(frame)
            }
            is Command.Speed -> listOf(TrionesProtocol.speed(command.percent, mode))
            else -> TrionesProtocol.encode(command)
        }
    }

    private fun seedFromSaved() {
        if (seeded) return
        val state = saved() ?: return
        seeded = true
        state.color?.let { color = it }
        state.brightness?.let { brightness = it.coerceIn(0, 100) }
        state.effectId?.let { mode = it }
    }
}
