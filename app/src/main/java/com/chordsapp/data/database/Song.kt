package com.chordsapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val bpm: Int = 120,
    val createdAt: Long = System.currentTimeMillis()
)
