package com.example.mahjongtracker.data.player

import androidx.room.Entity

@Entity(tableName = "players", primaryKeys = ["sessionId", "seat"])
data class Player(
    val sessionId: Int,
    val seat: Int, // 0-3, there are always exactly 4 players per session
    val name: String
)
