package com.example.mahjongtracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HandDao {
    @Insert
    suspend fun insert(hand: Hand): Long

    @Query("SELECT * FROM hands ORDER BY handId DESC")
    fun getHands(): Flow<List<Hand>>

    @Query(
        """
        SELECT COALESCE(SUM(change0), 0) AS seat0,
               COALESCE(SUM(change1), 0) AS seat1,
               COALESCE(SUM(change2), 0) AS seat2,
               COALESCE(SUM(change3), 0) AS seat3
        FROM hands
        """
    )
    fun getTotals(): Flow<ScoreTotals>

    @Query("DELETE FROM hands WHERE handId = (SELECT MAX(handId) FROM hands)")
    suspend fun deleteLast()

    @Query("DELETE FROM hands")
    suspend fun deleteAll()
}
