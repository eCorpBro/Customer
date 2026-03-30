package com.chordsapp.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs ORDER BY createdAt DESC")
    fun getAllSongs(): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSongById(songId: Long): Song?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: Song): Long

    @Update
    suspend fun updateSong(song: Song)

    @Delete
    suspend fun deleteSong(song: Song)

    @Query("SELECT * FROM song_lines WHERE songId = :songId ORDER BY lineNumber ASC")
    suspend fun getSongLines(songId: Long): List<SongLine>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongLine(songLine: SongLine)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongLines(songLines: List<SongLine>)

    @Query("DELETE FROM song_lines WHERE songId = :songId")
    suspend fun deleteAllSongLines(songId: Long)

    @Query("DELETE FROM song_lines WHERE id = :lineId")
    suspend fun deleteSongLine(lineId: Long)
}
