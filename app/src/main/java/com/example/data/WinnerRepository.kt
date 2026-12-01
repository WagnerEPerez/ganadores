package com.example.data

import kotlinx.coroutines.flow.Flow

sealed interface ValidationOutcome {
    data class NewWinner(val winner: WinnerEntity) : ValidationOutcome
    data class AlreadyWinner(val existingWinner: WinnerEntity) : ValidationOutcome
}

class WinnerRepository(private val winnerDao: WinnerDao) {
    val allWinners: Flow<List<WinnerEntity>> = winnerDao.getAllWinners()
    val totalCount: Flow<Int> = winnerDao.getWinnerCount()

    suspend fun validateOrRegister(
        digits: String,
        formattedDate: String,
        nowMillis: Long = System.currentTimeMillis()
    ): ValidationOutcome {
        val candidate = WinnerEntity(
            digits = digits,
            registeredAtText = formattedDate,
            createdAtMillis = nowMillis
        )
        val insertedRowId = winnerDao.insertWinner(candidate)
        return if (insertedRowId != -1L) {
            ValidationOutcome.NewWinner(candidate)
        } else {
            val existing = winnerDao.getWinnerByDigits(digits) ?: candidate
            ValidationOutcome.AlreadyWinner(existing)
        }
    }

    suspend fun deleteWinner(digits: String) {
        winnerDao.deleteWinnerByDigits(digits)
    }

    suspend fun clearAllWinners() {
        winnerDao.deleteAllWinners()
    }
}
