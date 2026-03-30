package com.chordsapp.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.chordsapp.R
import com.chordsapp.data.database.AppDatabase
import com.chordsapp.data.database.Song
import com.chordsapp.data.database.SongLine
import com.chordsapp.databinding.ActivityEditSongBinding
import com.chordsapp.ui.adapters.SongLinesEditorAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditSongActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditSongBinding
    private lateinit var linesAdapter: SongLinesEditorAdapter
    private val songLines = mutableListOf<SongLine>()
    
    private var editingSongId: Long = -1

    companion object {
        const val EXTRA_SONG_ID = "extra_song_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditSongBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingSongId = intent.getLongExtra(EXTRA_SONG_ID, -1)

        setupLinesRecyclerView()
        
        if (editingSongId != -1L) {
            loadSongForEditing()
        }

        binding.addLineButton.setOnClickListener {
            linesAdapter.addLine()
        }

        binding.saveSongButton.setOnClickListener {
            saveSong()
        }
    }

    private fun setupLinesRecyclerView() {
        linesAdapter = SongLinesEditorAdapter(songLines) {
            // Lines changed callback - can be used for auto-save
        }
        binding.linesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.linesRecyclerView.adapter = linesAdapter
    }

    private fun loadSongForEditing() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@EditSongActivity)
            val song = withContext(Dispatchers.IO) {
                db.songDao().getSongById(editingSongId)
            }
            
            song?.let {
                binding.songTitleEditText.setText(it.title)
                binding.songBpmEditText.setText(it.bpm.toString())
                
                val lines = withContext(Dispatchers.IO) {
                    db.songDao().getSongLines(editingSongId)
                }
                
                songLines.clear()
                songLines.addAll(lines)
                linesAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun saveSong() {
        val title = binding.songTitleEditText.text.toString().trim()
        val bpmText = binding.songBpmEditText.text.toString().trim()
        
        if (title.isEmpty()) {
            binding.songTitleEditText.error = getString(R.string.song_title_hint)
            return
        }
        
        val bpm = bpmText.toIntOrNull() ?: 120
        
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@EditSongActivity)
            
            val song = Song(
                id = if (editingSongId != -1L) editingSongId else 0,
                title = title,
                bpm = bpm,
                createdAt = System.currentTimeMillis()
            )
            
            val songId = withContext(Dispatchers.IO) {
                if (editingSongId != -1L) {
                    db.songDao().updateSong(song)
                    db.songDao().deleteAllSongLines(editingSongId)
                    editingSongId
                } else {
                    db.songDao().insertSong(song)
                }
            }
            
            // Save lines
            val linesToSave = linesAdapter.getLines().mapIndexed { index, line ->
                line.copy(songId = songId, lineNumber = index)
            }
            
            withContext(Dispatchers.IO) {
                db.songDao().insertSongLines(linesToSave)
            }
            
            finish()
        }
    }
}
