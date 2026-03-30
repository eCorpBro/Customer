package com.chordsapp.ui.activities

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.chordsapp.R
import com.chordsapp.data.database.AppDatabase
import com.chordsapp.data.database.SongLine
import com.chordsapp.databinding.ActivitySongViewerBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SongViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySongViewerBinding
    private var isAutoScrolling = false
    private val handler = Handler(Looper.getMainLooper())
    private var scrollSpeedMs = 100L // Default scroll interval
    
    companion object {
        const val EXTRA_SONG_ID = "extra_song_id"
        const val EXTRA_SONG_TITLE = "extra_song_title"
        const val EXTRA_SONG_BPM = "extra_song_bpm"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySongViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val songId = intent.getLongExtra(EXTRA_SONG_ID, -1)
        val songTitle = intent.getStringExtra(EXTRA_SONG_TITLE) ?: ""
        val songBpm = intent.getIntExtra(EXTRA_SONG_BPM, 120)

        binding.viewerTitleTextView.text = songTitle
        
        // Calculate initial scroll speed based on BPM
        scrollSpeedMs = calculateScrollSpeed(songBpm)
        
        loadSongContent(songId)
        
        setupAutoScrollControls()
    }

    private fun calculateScrollSpeed(bpm: Int): Long {
        // Higher BPM = faster scroll (lower delay)
        // Base formula: 60000 / BPM gives ms per beat
        // We use a fraction of that for smooth scrolling
        return (60000 / bpm / 4).coerceIn(20L, 500L)
    }

    private fun loadSongContent(songId: Long) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@SongViewerActivity)
            val lines = withContext(Dispatchers.IO) {
                db.songDao().getSongLines(songId)
            }
            
            binding.songContentLayout.removeAllViews()
            
            lines.forEach { line ->
                val lineLayout = layoutInflater.inflate(
                    R.layout.item_song_line_viewer, 
                    binding.songContentLayout, 
                    false
                )
                
                val chordsText = lineLayout.findViewById<android.widget.TextView>(R.id.viewerChordsTextView)
                val lyricsText = lineLayout.findViewById<android.widget.TextView>(R.id.viewerLyricsTextView)
                
                chordsText.text = line.chords
                lyricsText.text = line.lyrics
                
                binding.songContentLayout.addView(lineLayout)
            }
        }
    }

    private fun setupAutoScrollControls() {
        binding.toggleAutoScrollFab.setOnClickListener {
            toggleAutoScroll()
        }
        
        binding.speedSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    // Progress 0-100, map to speed
                    // Lower progress = slower scroll (higher delay)
                    // Higher progress = faster scroll (lower delay)
                    val maxDelay = 500L
                    val minDelay = 20L
                    scrollSpeedMs = maxDelay - ((progress * (maxDelay - minDelay)) / 100)
                }
            }
            
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun toggleAutoScroll() {
        isAutoScrolling = !isAutoScrolling
        
        if (isAutoScrolling) {
            binding.toggleAutoScrollFab.setImageResource(android.R.drawable.ic_media_pause)
            Toast.makeText(this, R.string.auto_scroll_started, Toast.LENGTH_SHORT).show()
            startAutoScroll()
        } else {
            binding.toggleAutoScrollFab.setImageResource(android.R.drawable.ic_media_play)
            Toast.makeText(this, R.string.auto_scroll_stopped, Toast.LENGTH_SHORT).show()
            stopAutoScroll()
        }
    }

    private val scrollRunnable = object : Runnable {
        override fun run() {
            if (isAutoScrolling) {
                binding.scrollView.smoothScrollBy(0, 2) // Scroll 2 pixels at a time
                handler.postDelayed(this, scrollSpeedMs)
            }
        }
    }

    private fun startAutoScroll() {
        handler.post(scrollRunnable)
    }

    private fun stopAutoScroll() {
        handler.removeCallbacks(scrollRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoScroll()
    }

    override fun onPause() {
        super.onPause()
        if (isAutoScrolling) {
            toggleAutoScroll()
        }
    }
}
