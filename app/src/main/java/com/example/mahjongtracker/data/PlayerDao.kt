package com.example.mahjongtracker.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY seat")
    fun getPlayers(): Flow<List<Player>>

    @Query("UPDATE players SET name = :name WHERE seat = :seat")
    suspend fun updateName(seat: Int, name: String)

    @Query("UPDATE players SET score = score + :amount WHERE seat = :seat")
    suspend fun updateScore(seat: Int, amount: Int)
}
