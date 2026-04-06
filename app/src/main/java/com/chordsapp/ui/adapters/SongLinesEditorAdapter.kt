package com.chordsapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import androidx.recyclerview.widget.RecyclerView
import com.chordsapp.R
import com.chordsapp.data.database.SongLine

class SongLinesEditorAdapter(
    private val lines: MutableList<SongLine>,
    private val onLineChanged: () -> Unit
) : RecyclerView.Adapter<SongLinesEditorAdapter.LineViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_line, parent, false)
        return LineViewHolder(view)
    }

    override fun onBindViewHolder(holder: LineViewHolder, position: Int) {
        holder.bind(lines[position])
    }

    override fun getItemCount(): Int = lines.size

    inner class LineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val chordsEditText: EditText = itemView.findViewById(R.id.chordsEditText)
        private val lyricsEditText: EditText = itemView.findViewById(R.id.lyricsEditText)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteLineButton)

        fun bind(line: SongLine) {
            chordsEditText.setText(line.chords)
            lyricsEditText.setText(line.lyrics)

            chordsEditText.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    line.chords = chordsEditText.text.toString()
                    onLineChanged()
                }
            }

            lyricsEditText.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    line.lyrics = lyricsEditText.text.toString()
                    onLineChanged()
                }
            }

            deleteButton.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    lines.removeAt(position)
                    // Renumber lines
                    lines.forEachIndexed { index, songLine ->
                        songLine.lineNumber = index
                    }
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, lines.size - position)
                    onLineChanged()
                }
            }
        }
    }

    fun addLine() {
        val newLine = SongLine(
            songId = 0,
            lineNumber = lines.size,
            lyrics = "",
            chords = ""
        )
        lines.add(newLine)
        notifyItemInserted(lines.size - 1)
        onLineChanged()
    }

    fun getLines(): List<SongLine> = lines.toList()
}
