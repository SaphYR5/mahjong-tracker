package com.example.mahjongtracker.scoring

import com.example.mahjongtracker.data.session.Wind
import org.junit.Test

class TryFaanCalculator {

    // Change the tiles and details, then run this to see the faan
    @Test
    fun tryHand() {
        val tiles = "111d 555b 789d 123d 22d 2f"
        val details = WinDetails(
            seatWind = Wind.EAST,
            prevailingWind = Wind.SOUTH,
            selfDraw = false,
            concealed = false,
            finalTile = false,
            kongWin = null
        )

        val result = FaanCalculator.calculate(tilesOf(tiles), details)
        println(tiles)
        if (result == null) {
            println("Not a winning hand")
        } else {
            result.rules.forEach { println("${it.label}: ${it.faan}") }
            println("Total: ${result.total}")
        }
    }
}
