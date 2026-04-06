package com.chordsapp.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.chordsapp.data.database.AppDatabase
import com.chordsapp.data.database.Song
import com.chordsapp.databinding.ActivityMainBinding
import com.chordsapp.ui.adapters.SongsListAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var songsAdapter: SongsListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSongsRecyclerView()
        
        binding.addSongFab.setOnClickListener {
            val intent = Intent(this, EditSongActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupSongsRecyclerView() {
        songsAdapter = SongsListAdapter { song ->
            openSongViewer(song)
        }
        
        binding.songsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.songsRecyclerView.adapter = songsAdapter
        
        loadSongs()
    }

    private fun loadSongs() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@MainActivity)
            
            withContext(Dispatchers.IO) {
                db.songDao().getAllSongs().collectLatest { songs ->
                    launch(Dispatchers.Main) {
                        songsAdapter.submitList(songs)
                    }
                }
            }
        }
    }

    private fun openSongViewer(song: Song) {
        val intent = Intent(this, SongViewerActivity::class.java).apply {
            putExtra(SongViewerActivity.EXTRA_SONG_ID, song.id)
            putExtra(SongViewerActivity.EXTRA_SONG_TITLE, song.title)
            putExtra(SongViewerActivity.EXTRA_SONG_BPM, song.bpm)
        }
        startActivity(intent)
    }
}
