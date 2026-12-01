package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WinnerDao {
    @Query("SELECT * FROM winners ORDER BY createdAtMillis DESC")
    fun getAllWinners(): Flow<List<WinnerEntity>>

    @Query("SELECT COUNT(*) FROM winners")
    fun getWinnerCount(): Flow<Int>

    @Query("SELECT * FROM winners WHERE digits = :digits LIMIT 1")
    suspend fun getWinnerByDigits(digits: String): WinnerEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWinner(winner: WinnerEntity): Long

    @Query("DELETE FROM winners WHERE digits = :digits")
    suspend fun deleteWinnerByDigits(digits: String)

    @Query("DELETE FROM winners")
    suspend fun deleteAllWinners()
}
