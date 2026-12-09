package com.example.mahjongtracker.scoring

object ScoreCalculator {
    const val PLAYER_COUNT = 4
    const val MIN_FAAN = 3
    const val MAX_FAAN = 10
    const val PENALTY_FAAN = 10

    val faanOptions: IntRange = MIN_FAAN..MAX_FAAN

    private val throwTable = listOf(16, 32, 48, 64, 96, 128, 192, 256)
    private val selfDrawTable = listOf(24, 48, 72, 96, 144, 192, 288, 384)

    fun throwPoints(faan: Int): Int {
        requireValidFaan(faan)
        return throwTable[faan - MIN_FAAN]
    }

    fun selfDrawPoints(faan: Int): Int {
        requireValidFaan(faan)
        return selfDrawTable[faan - MIN_FAAN]
    }

    /*
        Returns the score change for each seat (index 0-3).
        Winner is ignored for PENALTY, loser is ignored for SELF_DRAW, faan is ignored for PENALTY.
        Throws IllegalArgumentException if a needed input is missing or invalid.
    */
    fun calculate(type: WinType, winner: Int?, loser: Int?, faan: Int?): List<Int> {
        val changes = MutableList(PLAYER_COUNT) { 0 }

        when (type) {
            WinType.THROW -> {
                val (w, l, f) = checkWinnerLoserFaan(winner, loser, faan)
                val points = throwPoints(f)
                changes[w] += points
                changes[l] -= points
            }

            WinType.SELF_DRAW -> {
                val w = requireSeat(winner, "winner")
                val f = requireNotNull(faan) { "faan is required" }
                val each = selfDrawPoints(f) / (PLAYER_COUNT - 1)
                for (seat in 0 until PLAYER_COUNT) {
                    if (seat != w) {
                        changes[seat] -= each
                        changes[w] += each
                    }
                }
            }

            WinType.PAID_SELF_DRAW -> {
                val (w, l, f) = checkWinnerLoserFaan(winner, loser, faan)
                val points = selfDrawPoints(f)
                changes[w] += points
                changes[l] -= points
            }

            WinType.PENALTY -> {
                val l = requireSeat(loser, "loser")
                val each = selfDrawPoints(PENALTY_FAAN) / (PLAYER_COUNT - 1)
                for (seat in 0 until PLAYER_COUNT) {
                    if (seat != l) {
                        changes[seat] += each
                        changes[l] -= each
                    }
                }
            }
        }

        return changes
    }

    private fun checkWinnerLoserFaan(winner: Int?, loser: Int?, faan: Int?): Triple<Int, Int, Int> {
        val w = requireSeat(winner, "winner")
        val l = requireSeat(loser, "loser")
        require(w != l) { "winner and loser must be different players" }
        val f = requireNotNull(faan) { "faan is required" }
        return Triple(w, l, f)
    }

    private fun requireSeat(seat: Int?, role: String): Int {
        requireNotNull(seat) { "$role is required" }
        require(seat in 0 until PLAYER_COUNT) { "$role must be a seat from 0 to 3, was $seat" }
        return seat
    }

    private fun requireValidFaan(faan: Int) {
        require(faan in faanOptions) { "faan must be from $MIN_FAAN to $MAX_FAAN, was $faan" }
    }
}
