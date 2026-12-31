package com.kernoeb.fff3.protocol

/**
 * Triones / HappyLighting effects, in the order the vendor app numbers them.
 * [EffectInfo.id] is the mode byte 0x25..0x38 sent inside `BB <mode> <speed> 44`.
 * Names come from HappyLighting's `res/values/arrays.xml` (`mods`).
 */
object TrionesCatalog {
    val effects: List<EffectInfo> = listOf(
        EffectInfo(0x25, "Rainbow pulsating", "Pulsating"),
        EffectInfo(0x26, "Red pulsating", "Pulsating"),
        EffectInfo(0x27, "Green pulsating", "Pulsating"),
        EffectInfo(0x28, "Blue pulsating", "Pulsating"),
        EffectInfo(0x29, "Yellow pulsating", "Pulsating"),
        EffectInfo(0x2A, "Cyan pulsating", "Pulsating"),
        EffectInfo(0x2B, "Purple pulsating", "Pulsating"),
        EffectInfo(0x2C, "White pulsating", "Pulsating"),
        EffectInfo(0x2D, "Red/Green pulsating", "Pulsating"),
        EffectInfo(0x2E, "Red/Blue pulsating", "Pulsating"),
        EffectInfo(0x2F, "Green/Blue pulsating", "Pulsating"),
        EffectInfo(0x30, "Rainbow flashing", "Flashing"),
        EffectInfo(0x31, "Red flashing", "Flashing"),
        EffectInfo(0x32, "Green flashing", "Flashing"),
        EffectInfo(0x33, "Blue flashing", "Flashing"),
        EffectInfo(0x34, "Yellow flashing", "Flashing"),
        EffectInfo(0x35, "Cyan flashing", "Flashing"),
        EffectInfo(0x36, "Purple flashing", "Flashing"),
        EffectInfo(0x37, "White flashing", "Flashing"),
        EffectInfo(0x38, "Rainbow jumping", "Flashing"),
    )
}
