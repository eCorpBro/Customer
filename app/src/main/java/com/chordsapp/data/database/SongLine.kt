package com.chordsapp.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "song_lines",
    foreignKeys = [
        ForeignKey(
            entity = Song::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("songId")]
)
data class SongLine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val lineNumber: Int,
    val lyrics: String = "",
    val chords: String = ""
)
