package com.example.mahjongtracker.data.session

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Int = 0,
    val name: String,
    val lastAccessed: Long,
    val prevailingWind: Wind = Wind.EAST,
    val dealerSeat: Int = 0
)
