package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "winners")
data class WinnerEntity(
    @PrimaryKey
    val digits: String,
    val registeredAtText: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
