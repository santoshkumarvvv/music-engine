package com.mikasa.engine

import com.mikasa.music.R

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load

class SongAdapter(
    private val onSongClick: (position: Int, track: TrackItem) -> Unit,
    private val onPlayNextClick: (track: TrackItem) -> Unit = {},
    private val onToggleStarClick: (track: TrackItem) -> Unit = {},
    private val onOpenArtistClick: (artistName: String, thumbnail: String?, anchorView: View) -> Unit = { _, _, _ -> },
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
        if (playingVideoId == videoId) return
        val oldId = playingVideoId
        playingVideoId = videoId
        if (oldId != null) {
            val oldIdx = items.indexOfFirst { it.videoId == oldId }
            if (oldIdx >= 0) notifyItemChanged(oldIdx)
        }
        if (videoId != null) {
            val newIdx = items.indexOfFirst { it.videoId == videoId }
            if (newIdx >= 0) notifyItemChanged(newIdx)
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
        holder.bind(
            track = track,
            isPlaying = isPlaying,
            onRowClick = {
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onSongClick(pos, items[pos])
                }
            },
            onMenuClick = { anchor, thumbView ->
                val context = anchor.context
                val popup = PopupMenu(context, anchor)
                val isStarred = MusicPlayerController.isTrackStarred(track.videoId)
                popup.menu.add(0, 1, 0, "Play now")
                popup.menu.add(0, 2, 1, "Play next")
                popup.menu.add(0, 3, 2, if (isStarred) "Remove from Starred" else "Add to Starred")
                popup.menu.add(0, 4, 3, "Go to artist")
                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.itemId) {
                        1 -> {
                            val pos = holder.bindingAdapterPosition
                            if (pos != RecyclerView.NO_POSITION) onSongClick(pos, items[pos])
                            true
                        }
                        2 -> {
                            onPlayNextClick(track)
                            true
                        }
                        3 -> {
                            onToggleStarClick(track)
                            true
                        }
                        4 -> {
                            onOpenArtistClick(extractPrimaryArtistName(track.artist), track.thumbnail, thumbView)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            },
        )
    }

    override fun getItemCount(): Int = items.size

    class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val rowSongRoot: View = itemView.findViewById(R.id.rowSongRoot)
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvArtist: TextView = itemView.findViewById(R.id.tvArtist)
        private val btnSongMenu: ImageButton = itemView.findViewById(R.id.btnSongMenu)

        fun bind(
            track: TrackItem,
            isPlaying: Boolean,
            onRowClick: () -> Unit,
            onMenuClick: (anchor: View, thumbView: View) -> Unit,
        ) {
            val ctx = itemView.context
            tvTitle.text = track.title
            tvArtist.text = if (track.duration != "--:--") {
                "${track.artist} • ${track.duration}"
            } else {
                track.artist
            }

            ivThumbnail.load(track.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }

            if (isPlaying) {
                tvTitle.setTextColor(ContextCompat.getColor(ctx, R.color.gold_bright))
            } else {
                tvTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            }

            rowSongRoot.setOnClickListener { onRowClick() }
            btnSongMenu.setOnClickListener { onMenuClick(btnSongMenu, ivThumbnail) }
        }
    }
}
