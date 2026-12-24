package com.example.mahjongtracker.ui.recordwin

import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.scoring.ScoreCalculator
import com.example.mahjongtracker.scoring.WinType

// What has been picked so far on the Record Win screen
data class RecordWinForm(
    val type: WinType = WinType.THROW,
    val winner: Int? = null,
    val loser: Int? = null,
    val faan: Int? = null
) {
    fun isValid(): Boolean {
        if (type.needsWinner && winner == null) return false
        if (type.needsLoser && loser == null) return false
        if (type.needsFaan && faan == null) return false
        if (type.needsWinner && type.needsLoser && winner == loser) return false
        return true
    }

    fun preview(): List<Int>? =
        if (isValid()) ScoreCalculator.calculate(type, winner, loser, faan) else null

    fun toHand(sessionId: Int, timestamp: Long): Hand {
        check(isValid()) { "form is not complete" }
        return Hand.record(sessionId, type, winner, loser, faan, timestamp)
    }
}
