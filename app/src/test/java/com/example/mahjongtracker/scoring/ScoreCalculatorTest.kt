package com.example.mahjongtracker.scoring

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {

    // Faan tables

    @Test
    fun throwPoints_matchesRulebook() {
        val expected = listOf(16, 32, 48, 64, 96, 128, 192, 256)
        assertEquals(expected, (3..10).map { ScoreCalculator.throwPoints(it) })
    }

    @Test
    fun selfDrawPoints_matchesRulebook() {
        val expected = listOf(24, 48, 72, 96, 144, 192, 288, 384)
        assertEquals(expected, (3..10).map { ScoreCalculator.selfDrawPoints(it) })
    }

    @Test(expected = IllegalArgumentException::class)
    fun throwPoints_faanBelowMinimum_throws() {
        ScoreCalculator.throwPoints(2)
    }

    @Test(expected = IllegalArgumentException::class)
    fun selfDrawPoints_faanAboveMaximum_throws() {
        ScoreCalculator.selfDrawPoints(11)
    }

    // Win types

    @Test
    fun throw_loserPaysWinner() {
        val changes = ScoreCalculator.calculate(WinType.THROW, winner = 0, loser = 2, faan = 5)
        assertEquals(listOf(48, 0, -48, 0), changes)
    }

    @Test
    fun selfDraw_otherThreeEachPayAThird() {
        val changes = ScoreCalculator.calculate(WinType.SELF_DRAW, winner = 1, loser = null, faan = 10)
        assertEquals(listOf(-128, 384, -128, -128), changes)
    }

    @Test
    fun selfDraw_ignoresLoser() {
        val changes = ScoreCalculator.calculate(WinType.SELF_DRAW, winner = 1, loser = 3, faan = 3)
        assertEquals(listOf(-8, 24, -8, -8), changes)
    }

    @Test
    fun paidSelfDraw_loserPaysFullSelfDraw() {
        val changes = ScoreCalculator.calculate(WinType.PAID_SELF_DRAW, winner = 3, loser = 0, faan = 7)
        assertEquals(listOf(-144, 0, 0, 144), changes)
    }

    @Test
    fun penalty_loserPays384_othersGet128() {
        val changes = ScoreCalculator.calculate(WinType.PENALTY, winner = null, loser = 2, faan = null)
        assertEquals(listOf(128, 128, -384, 128), changes)
    }

    @Test
    fun everyValidHand_sumsToZero() {
        for (type in WinType.values()) {
            for (faan in 3..10) {
                for (winner in 0..3) {
                    for (loser in 0..3) {
                        if (winner == loser) continue
                        val changes = ScoreCalculator.calculate(type, winner, loser, faan)
                        assertEquals("$type w=$winner l=$loser f=$faan", 0, changes.sum())
                    }
                }
            }
        }
    }

    // Invalid input

    @Test(expected = IllegalArgumentException::class)
    fun throw_sameWinnerAndLoser_throws() {
        ScoreCalculator.calculate(WinType.THROW, winner = 1, loser = 1, faan = 5)
    }

    @Test(expected = IllegalArgumentException::class)
    fun throw_missingLoser_throws() {
        ScoreCalculator.calculate(WinType.THROW, winner = 1, loser = null, faan = 5)
    }

    @Test(expected = IllegalArgumentException::class)
    fun selfDraw_missingFaan_throws() {
        ScoreCalculator.calculate(WinType.SELF_DRAW, winner = 1, loser = null, faan = null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun penalty_seatOutOfRange_throws() {
        ScoreCalculator.calculate(WinType.PENALTY, winner = null, loser = 4, faan = null)
    }
}
