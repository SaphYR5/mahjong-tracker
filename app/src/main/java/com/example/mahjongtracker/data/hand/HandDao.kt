package com.example.mahjongtracker.data.hand

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HandDao {
    @Insert
    suspend fun insert(hand: Hand): Long

    @Query("SELECT * FROM hands WHERE sessionId = :sessionId ORDER BY handId DESC")
    fun getHands(sessionId: Int): Flow<List<Hand>>

    @Query(
        """
        SELECT COALESCE(SUM(change0), 0) AS seat0,
               COALESCE(SUM(change1), 0) AS seat1,
               COALESCE(SUM(change2), 0) AS seat2,
               COALESCE(SUM(change3), 0) AS seat3
        FROM hands
        WHERE sessionId = :sessionId
        """
    )
    fun getTotals(sessionId: Int): Flow<ScoreTotals>

    @Query("DELETE FROM hands WHERE handId = :handId")
    suspend fun deleteHand(handId: Int)

    @Query("DELETE FROM hands WHERE sessionId = :sessionId")
    suspend fun deleteAll(sessionId: Int)
}
