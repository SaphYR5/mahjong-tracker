package com.example.mahjongtracker.ui.common

fun formatPreview(changes: List<Int>, names: List<String>): String =
    changes.withIndex()
        .filter { it.value != 0 }
        .joinToString(", ") { (seat, change) ->
            val name = names.getOrElse(seat) { "Player ${seat + 1}" }
            val sign = if (change > 0) "+" else ""
            "$name $sign$change"
        }
