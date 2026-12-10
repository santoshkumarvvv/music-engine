package com.metrolist.innertube

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.card.MaterialCardView

class SongAdapter(
    private val onSongClick: (position: Int, track: TrackItem) -> Unit,
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    private val items = mutableListOf<TrackItem>()
    private var playingVideoId: String? = null

    fun submitList(newItems: List<TrackItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun getItems(): List<TrackItem> = items.toList()

    fun setPlayingVideoId(videoId: String?) {
        val oldId = playingVideoId
        playingVideoId = videoId
        if (oldId != null) {
            val oldIndex = items.indexOfFirst { it.videoId == oldId }
            if (oldIndex >= 0) notifyItemChanged(oldIndex)
        }
        if (videoId != null) {
            val newIndex = items.indexOfFirst { it.videoId == videoId }
            if (newIndex >= 0) notifyItemChanged(newIndex)
        }
    }

    fun updateTrackDuration(videoId: String, formattedDuration: String) {
        if (formattedDuration.isBlank() || formattedDuration == "0:00") return
        val index = items.indexOfFirst { it.videoId == videoId }
        if (index >= 0 && items[index].duration != formattedDuration) {
            items[index] = items[index].copy(duration = formattedDuration)
            notifyItemChanged(index)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_card, parent, false)
        return SongViewHolder(view)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val track = items[position]
        val isPlaying = track.videoId == playingVideoId
        holder.bind(track, isPlaying) {
            val currentPos = holder.bindingAdapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                onSongClick(currentPos, items[currentPos])
            }
        }
    }

    override fun getItemCount(): Int = items.size

    class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardSong: MaterialCardView = itemView.findViewById(R.id.cardSong)
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvArtist: TextView = itemView.findViewById(R.id.tvArtist)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)

        fun bind(track: TrackItem, isPlaying: Boolean, onClick: () -> Unit) {
            val context = itemView.context
            tvTitle.text = track.title
            tvArtist.text = track.artist
            tvDuration.text = track.duration

            ivThumbnail.load(track.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }

            if (isPlaying) {
                cardSong.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface_card_active))
                cardSong.strokeColor = ContextCompat.getColor(context, R.color.gold_primary)
                cardSong.strokeWidth = (1.6f * context.resources.displayMetrics.density).toInt()
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.gold_bright))
            } else {
                cardSong.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface_card))
                cardSong.strokeColor = ContextCompat.getColor(context, R.color.gold_stroke)
                cardSong.strokeWidth = (1.0f * context.resources.displayMetrics.density).toInt()
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            }

            cardSong.setOnClickListener { onClick() }
        }
    }
}
