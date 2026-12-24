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

    @Query("SELECT * FROM sessions WHERE sessionId = :sessionId")
    fun getSession(sessionId: Int): Flow<Session>

    @Insert
    suspend fun insertSession(session: Session): Long

    @Insert
    suspend fun insertPlayers(players: List<Player>)

    @Query("UPDATE sessions SET name = :name WHERE sessionId = :sessionId")
    suspend fun updateName(sessionId: Int, name: String)

    @Query("UPDATE sessions SET lastAccessed = :lastAccessed WHERE sessionId = :sessionId")
    suspend fun updateLastAccessed(sessionId: Int, lastAccessed: Long)

    @Query("UPDATE sessions SET prevailingWind = :wind WHERE sessionId = :sessionId")
    suspend fun updatePrevailingWind(sessionId: Int, wind: Wind)

    @Query("UPDATE sessions SET dealerSeat = :seat WHERE sessionId = :sessionId")
    suspend fun updateDealer(sessionId: Int, seat: Int)

    @Query("DELETE FROM sessions WHERE sessionId = :sessionId")
    suspend fun deleteSessionRow(sessionId: Int)

    @Query("DELETE FROM players WHERE sessionId = :sessionId")
    suspend fun deletePlayers(sessionId: Int)

    @Query("DELETE FROM hands WHERE sessionId = :sessionId")
    suspend fun deleteHands(sessionId: Int)

    // Deletes a session with its players and hands
    @Transaction
    suspend fun deleteSession(sessionId: Int) {
        deleteHands(sessionId)
        deletePlayers(sessionId)
        deleteSessionRow(sessionId)
    }

    // A blank name becomes "Session #n"
    suspend fun renameSession(sessionId: Int, name: String) {
        updateName(sessionId, name.ifBlank { "Session #$sessionId" })
    }

    // Adds a session with 4 players
    @Transaction
    suspend fun createSession(name: String, timestamp: Long): Int {
        val sessionId = insertSession(Session(name = name, lastAccessed = timestamp)).toInt()
        renameSession(sessionId, name)
        insertPlayers(List(4) { seat -> Player(sessionId, seat, "Player ${seat + 1}") })
        return sessionId
    }
}
