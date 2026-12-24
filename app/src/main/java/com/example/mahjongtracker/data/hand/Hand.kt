package com.example.mahjongtracker.data.hand

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mahjongtracker.scoring.ScoreCalculator
import com.example.mahjongtracker.scoring.WinType

// One recorded win (or penalty) and the score change it gave each seat
@Entity(tableName = "hands")
data class Hand(
    @PrimaryKey(autoGenerate = true)
    val handId: Int = 0,
    val sessionId: Int,
    val type: WinType,
    val winnerSeat: Int?, // null for PENALTY
    val loserSeat: Int?, // null for SELF_DRAW
    val faan: Int?, // null for PENALTY
    val timestamp: Long,
    val change0: Int,
    val change1: Int,
    val change2: Int,
    val change3: Int
) {
    fun changes(): List<Int> =
        listOf(change0, change1, change2, change3)

    companion object {
        // Builds a hand with its score changes worked out by ScoreCalculator.
        // Inputs the win type doesn't use are stored as null.
        fun record(
            sessionId: Int,
            type: WinType,
            winner: Int?,
            loser: Int?,
            faan: Int?,
            timestamp: Long
        ): Hand {
            val usedWinner = if (type.needsWinner) winner else null
            val usedLoser = if (type.needsLoser) loser else null
            val usedFaan = if (type.needsFaan) faan else null
            val changes = ScoreCalculator.calculate(type, usedWinner, usedLoser, usedFaan)
            return Hand(
                sessionId = sessionId,
                type = type,
                winnerSeat = usedWinner,
                loserSeat = usedLoser,
                faan = usedFaan,
                timestamp = timestamp,
                change0 = changes[0],
                change1 = changes[1],
                change2 = changes[2],
                change3 = changes[3]
            )
        }
    }
}
