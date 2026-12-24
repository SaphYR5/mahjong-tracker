package com.example.mahjongtracker.data.session

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.mahjongtracker.data.player.Player
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM sessions ORDER BY lastAccessed DESC, sessionId DESC")
    fun getSessions(): Flow<List<SessionWithPlayers>>

    @Insert
    suspend fun insertSession(session: Session): Long

    @Insert
    suspend fun insertPlayers(players: List<Player>)

    @Query("UPDATE sessions SET name = :name WHERE sessionId = :sessionId")
    suspend fun updateName(sessionId: Int, name: String)

    @Query("UPDATE sessions SET lastAccessed = :lastAccessed WHERE sessionId = :sessionId")
    suspend fun updateLastAccessed(sessionId: Int, lastAccessed: Long)

    // Adds a session with 4 players, a blank name becomes "Session #n"
    @Transaction
    suspend fun createSession(name: String, timestamp: Long): Int {
        val sessionId = insertSession(Session(name = name, lastAccessed = timestamp)).toInt()
        if (name.isBlank()) {
            updateName(sessionId, "Session #$sessionId")
        }
        insertPlayers(List(4) { seat -> Player(sessionId, seat, "Player ${seat + 1}") })
        return sessionId
    }
}
