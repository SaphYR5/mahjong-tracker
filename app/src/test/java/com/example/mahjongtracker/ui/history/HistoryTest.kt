package com.example.mahjongtracker.ui.history

import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.scoring.WinType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryTest {
    private val names = listOf("A", "B", "C", "D")
    private val players = names.mapIndexed { seat, name -> Player(1, seat, name) }

    @Test
    fun describeHand_throw() {
        val hand = Hand.record(1, WinType.THROW, winner = 0, loser = 1, faan = 5, timestamp = 0L)
        assertEquals("A won 5 faan from B", describeHand(hand, names))
    }

    @Test
    fun describeHand_selfDraw() {
        val hand = Hand.record(1, WinType.SELF_DRAW, winner = 2, loser = null, faan = 10, timestamp = 0L)
        assertEquals("C self drew 10 faan", describeHand(hand, names))
    }

    @Test
    fun describeHand_paidSelfDraw() {
        val hand = Hand.record(1, WinType.PAID_SELF_DRAW, winner = 3, loser = 0, faan = 7, timestamp = 0L)
        assertEquals("D self drew 7 faan and A pays", describeHand(hand, names))
    }

    @Test
    fun describeHand_penalty() {
        val hand = Hand.record(1, WinType.PENALTY, winner = null, loser = 1, faan = null, timestamp = 0L)
        assertEquals("B declared a false win", describeHand(hand, names))
    }

    // toHistoryUiState

    @Test
    fun toHistoryUiState_numbersNewestHandHighest() {
        val newest = Hand.record(1, WinType.PENALTY, null, 1, null, 2L).copy(handId = 9)
        val oldest = Hand.record(1, WinType.THROW, 0, 1, 3, 1L).copy(handId = 4)
        val state = toHistoryUiState(listOf(newest, oldest), players)
        assertEquals(listOf(9, 4), state.hands.map { it.handId })
        assertEquals(listOf(2, 1), state.hands.map { it.number })
    }

    @Test
    fun toHistoryUiState_includesDescriptionAndChanges() {
        val hand = Hand.record(1, WinType.THROW, 0, 2, 5, 0L).copy(handId = 1)
        val item = toHistoryUiState(listOf(hand), players).hands.single()
        assertEquals("A won 5 faan from C", item.description)
        assertEquals("A +48, C -48", item.changes)
    }

    @Test
    fun toHistoryUiState_noHands_isEmpty() {
        assertTrue(toHistoryUiState(emptyList(), players).hands.isEmpty())
    }
}
