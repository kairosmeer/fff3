package com.kernoeb.fff3.ui.control

import com.kernoeb.fff3.data.Favourite
import com.kernoeb.fff3.protocol.Command
import com.kernoeb.fff3.protocol.Rgb
import org.junit.Assert.assertEquals
import org.junit.Test

class ControlFavouritesTest {

    private fun favourite(id: String, commands: List<Command>) =
        Favourite(id = id, name = id, commands = commands)

    @Test
    fun onlyStaticColourFavouritesShowOnTheColourTab() {
        val all = listOf(
            favourite("mint", listOf(Command.Power(true), Command.Color(Rgb(0x00FF88)), Command.Brightness(60))),
            favourite("effect", listOf(Command.Power(true), Command.Effect(0x25, 50))),
            favourite("no-colour", listOf(Command.Power(true), Command.Brightness(40))),
            favourite("mixed", listOf(Command.Color(Rgb(0xFF0000)), Command.Effect(0x26))),
            favourite("second", listOf(Command.Color(Rgb(0xFF0000)))),
        )
        assertEquals(listOf("mint", "second"), colourFavourites(all).map { it.name })
    }

    @Test
    fun orderMatchesSavedOrder() {
        val all = listOf(
            favourite("a", listOf(Command.Color(Rgb.White))),
            favourite("b", listOf(Command.Color(Rgb.Black))),
            favourite("c", listOf(Command.Color(Rgb(0x123456)))),
        )
        assertEquals(listOf("a", "b", "c"), colourFavourites(all).map { it.name })
    }
}
