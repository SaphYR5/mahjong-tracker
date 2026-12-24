package com.example.mahjongtracker.data.hand

import com.example.mahjongtracker.scoring.WinType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HandTest {

    @Test
    fun record_throw_storesInputsAndChanges() {
        val hand = Hand.record(1, WinType.THROW, winner = 0, loser = 2, faan = 5, timestamp = 100L)
        assertEquals(WinType.THROW, hand.type)
        assertEquals(0, hand.winnerSeat)
        assertEquals(2, hand.loserSeat)
        assertEquals(5, hand.faan)
        assertEquals(100L, hand.timestamp)
        assertEquals(listOf(48, 0, -48, 0), hand.changes())
    }

    @Test
    fun record_selfDraw_dropsLoser() {
        val hand = Hand.record(1, WinType.SELF_DRAW, winner = 1, loser = 3, faan = 3, timestamp = 0L)
        assertNull(hand.loserSeat)
        assertEquals(listOf(-8, 24, -8, -8), hand.changes())
    }

    @Test
    fun record_penalty_dropsWinnerAndFaan() {
        val hand = Hand.record(1, WinType.PENALTY, winner = 0, loser = 2, faan = 7, timestamp = 0L)
        assertNull(hand.winnerSeat)
        assertNull(hand.faan)
        assertEquals(listOf(128, 128, -384, 128), hand.changes())
    }

    @Test
    fun scoreTotals_asList_isInSeatOrder() {
        assertEquals(listOf(1, 2, 3, 4), ScoreTotals(1, 2, 3, 4).asList())
    }
}
