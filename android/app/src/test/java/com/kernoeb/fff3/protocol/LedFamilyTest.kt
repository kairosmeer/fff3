package com.kernoeb.fff3.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedFamilyTest {

    @Test
    fun detectsFamiliesInOrder() {
        assertEquals(LedFamily.DOM, LedFamily.detect("ELK-BLEDOM"))
        assertEquals(LedFamily.DOM, LedFamily.detect("ELK-BLEDOM   "))
        assertEquals(LedFamily.DOM, LedFamily.detect("ELK-HR01"))
        assertEquals(LedFamily.DOM, LedFamily.detect("CLK-BLEDDM"))
        assertEquals(LedFamily.DOB, LedFamily.detect("ELK-BLEDOB"))
        assertEquals(LedFamily.DOM, LedFamily.detect("ELK-BLEXYZ"))
        assertEquals(LedFamily.MELK, LedFamily.detect("MELK-OA10"))
        assertEquals(LedFamily.MELK_SCENE, LedFamily.detect("MELK-OC21"))
        assertEquals(LedFamily.MELK_SCENE, LedFamily.detect("MELK-OD"))
        assertEquals(LedFamily.MELK_SCENE, LedFamily.detect("MELK-OF"))
        assertEquals(LedFamily.TRIONES, LedFamily.detect("Triones:A1"))
        assertEquals(LedFamily.TRIONES, LedFamily.detect("Triones-FFFFF10000"))
        assertEquals(LedFamily.TRIONES, LedFamily.detect("Dream~1A2B"))
        assertEquals(LedFamily.TRIONES, LedFamily.detect("QLAMP-01"))
    }

    @Test
    fun unsupportedNamesGiveNull() {
        assertNull(LedFamily.detect(null))
        assertNull(LedFamily.detect(""))
        assertNull(LedFamily.detect("LEDDMX-00"))
        assertNull(LedFamily.detect("elk-bledom"))
    }

    @Test
    fun capabilitiesFilterCommands() {
        assertTrue(LedFamily.DOM.supports(Command.MicEnabled(true)))
        assertFalse(LedFamily.DOB.supports(Command.MicEnabled(true)))
        assertFalse(LedFamily.DOM.supports(Command.Scene(1)))
        assertFalse(LedFamily.MELK.supports(Command.Scene(1)))
        assertTrue(LedFamily.MELK_SCENE.supports(Command.Scene(1)))
        assertFalse(LedFamily.MELK_SCENE.supports(Command.Scene(200)))
        assertTrue(LedFamily.MELK.supports(Command.PixelCount(100)))
        assertFalse(LedFamily.DOM.supports(Command.PixelCount(100)))
        assertTrue(LedFamily.MELK.supports(Command.Effect(212)))
        assertFalse(LedFamily.MELK.supports(Command.Effect(213)))
        assertTrue(LedFamily.TRIONES.supports(Command.Brightness(50)))
        assertTrue(LedFamily.TRIONES.supports(Command.Effect(0x25)))
        assertFalse(LedFamily.TRIONES.supports(Command.Effect(0x24)))
        assertFalse(LedFamily.TRIONES.supports(Command.Schedule(ScheduleAction.TurnOn, 0, 0, emptySet())))
        assertFalse(LedFamily.TRIONES.supports(Command.MicEnabled(true)))
        assertFalse(LedFamily.TRIONES.supports(Command.WireOrder(ChannelOrder.RGB)))
        assertFalse(LedFamily.TRIONES.supports(Command.PixelCount(100)))
    }

    @Test
    fun cataloguesMatchTheReport() {
        assertEquals(29, DomCatalog.effects.size)
        assertEquals((0..28).toList(), DomCatalog.effects.map { it.id }.sorted())
        assertEquals(213, MelkCatalog.effects.size)
        assertEquals(213, MelkCatalog.effects.map { it.id }.toSet().size)
        assertEquals(33, MelkCatalog.scenes.size)
        assertEquals(4, DomCatalog.micModes.size)
        assertEquals(8, MelkCatalog.micModes.size)
        assertEquals(20, TrionesCatalog.effects.size)
        assertEquals((0x25..0x38).toList(), TrionesCatalog.effects.map { it.id })
    }
}
