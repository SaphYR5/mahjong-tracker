package com.example.mahjongtracker.data.hand

// Each seat's total score, summed from every hand in a session
data class ScoreTotals(
    val seat0: Int,
    val seat1: Int,
    val seat2: Int,
    val seat3: Int
) {
    fun asList(): List<Int> = listOf(seat0, seat1, seat2, seat3)
}
