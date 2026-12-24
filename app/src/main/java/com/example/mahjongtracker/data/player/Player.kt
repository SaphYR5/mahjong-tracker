package com.example.mahjongtracker.data.player

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class Player(
    @PrimaryKey
    val seat: Int, // 0-3, there are always exactly 4 players
    val name: String
)
