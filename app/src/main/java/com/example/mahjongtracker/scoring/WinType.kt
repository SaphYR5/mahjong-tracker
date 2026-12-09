package com.example.mahjongtracker.scoring

// Which inputs the Record Win screen needs to show for each type of win
enum class WinType(
    val label: String,
    val needsWinner: Boolean,
    val needsLoser: Boolean,
    val needsFaan: Boolean
) {
    THROW("Throw", needsWinner = true, needsLoser = true, needsFaan = true),
    SELF_DRAW("Self-draw", needsWinner = true, needsLoser = false, needsFaan = true),
    PAID_SELF_DRAW("Paid self-draw", needsWinner = true, needsLoser = true, needsFaan = true),
    PENALTY("Penalty", needsWinner = false, needsLoser = true, needsFaan = false)
}
