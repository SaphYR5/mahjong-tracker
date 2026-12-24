package com.example.mahjongtracker.ui.history

import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.scoring.WinType

fun describeHand(hand: Hand, names: List<String>): String {
    val name = { seat: Int? -> seat?.let { names.getOrElse(it) { "Player ${it + 1}" } } ?: "?" }
    val winner = name(hand.winnerSeat)
    val loser = name(hand.loserSeat)
    return when (hand.type) {
        WinType.THROW -> "$winner won ${hand.faan} faan from $loser"
        WinType.SELF_DRAW -> "$winner self drew ${hand.faan} faan"
        WinType.PAID_SELF_DRAW -> "$winner self drew ${hand.faan} faan and $loser pays"
        WinType.PENALTY -> "$loser declared a false win"
    }
}
