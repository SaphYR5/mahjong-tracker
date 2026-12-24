package com.example.mahjongtracker.data.player

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players WHERE sessionId = :sessionId ORDER BY seat")
    fun getPlayers(sessionId: Int): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE sessionId = :sessionId AND seat = :seat")
    suspend fun getPlayer(sessionId: Int, seat: Int): Player?

    @Query("UPDATE players SET name = :name WHERE sessionId = :sessionId AND seat = :seat")
    suspend fun updateName(sessionId: Int, seat: Int, name: String)
}
