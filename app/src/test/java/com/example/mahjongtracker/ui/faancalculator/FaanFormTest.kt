package com.example.mahjongtracker.ui.faancalculator

import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.scoring.FaanRule.*
import com.example.mahjongtracker.scoring.KongWin
import com.example.mahjongtracker.scoring.tilesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class FaanFormTest {

    private fun inputOf(text: String) = tilesOf(text).fold(TileInput()) { input, tile -> input.press(tile) }
    private val hand = inputOf("123d 456d 789b 234c 55c 4f")
    private val kongHand = inputOf("1111d 456d 789b 234c 55c 4f")

    @Test
    fun seatWind_followsTheDealer() {
        assertEquals(listOf(Wind.EAST, Wind.SOUTH, Wind.WEST, Wind.NORTH), (0..3).map { seatWind(it, 0) })
        assertEquals(listOf(Wind.WEST, Wind.NORTH, Wind.EAST, Wind.SOUTH), (0..3).map { seatWind(it, 2) })
    }

    @Test
    fun result_needsAWinnerAndAWinningHand() {
        assertNull(FaanForm(tileInput = hand).result(0, Wind.EAST))
        assertNull(FaanForm(winner = 0).result(0, Wind.EAST))
        assertEquals(listOf(COMMON_HAND), FaanForm(hand, winner = 0).result(0, Wind.EAST)?.rules)
    }

    @Test
    fun result_usesTheWinnersSeatWind() {
        val form = FaanForm(inputOf("south3 123d 456b 789c 99c 4f"), winner = 1)
        assertEquals(listOf(SEAT_WIND), form.result(dealerSeat = 0, prevailingWind = Wind.EAST)?.rules)
        assertEquals(listOf(PREVAILING_WIND), form.result(dealerSeat = 1, prevailingWind = Wind.SOUTH)?.rules)
    }

    @Test
    fun kong_cancelsConcealed() {
        val form = FaanForm(kongHand, winner = 0, concealed = true)
        assertFalse(form.canBeConcealed)
        assertEquals(emptyList<Any>(), form.result(0, Wind.EAST)?.rules)
    }

    @Test
    fun possibleKongWins_dependOnSelfDrawAndKong() {
        assertEquals(listOf(KongWin.ROBBING_KONG), FaanForm(hand).possibleKongWins)
        assertEquals(emptyList<KongWin>(), FaanForm(hand, selfDraw = true).possibleKongWins)
        assertEquals(
            listOf(KongWin.WIN_BY_KONG, KongWin.WIN_BY_DOUBLE_KONG),
            FaanForm(kongHand, selfDraw = true).possibleKongWins
        )
    }

    @Test
    fun impossibleKongWin_isIgnored() {
        val form = FaanForm(hand, winner = 0, selfDraw = true, kongWin = KongWin.ROBBING_KONG)
        assertNull(form.currentKongWin)
        assertEquals(listOf(COMMON_HAND, SELF_DRAW), form.result(0, Wind.EAST)?.rules)
    }
}
