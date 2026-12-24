package com.example.mahjongtracker.data.player

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY seat")
    fun getPlayers(): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE seat = :seat")
    suspend fun getPlayer(seat: Int): Player?

    @Query("UPDATE players SET name = :name WHERE seat = :seat")
    suspend fun updateName(seat: Int, name: String)
}
