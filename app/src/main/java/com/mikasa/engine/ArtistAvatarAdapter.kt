package com.mikasa.engine

import com.mikasa.music.R

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.RelativeCornerSize
import com.google.android.material.shape.ShapeAppearanceModel

class ArtistAvatarAdapter(
    private val forceCircular: Boolean = false,
    private val onArtistClick: (artist: ArtistProfile, avatarView: View) -> Unit,
) : RecyclerView.Adapter<ArtistAvatarAdapter.ArtistViewHolder>() {

    private val items = mutableListOf<ArtistProfile>()

    fun submitList(newItems: List<ArtistProfile>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtistViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_artist_avatar, parent, false)
        return ArtistViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArtistViewHolder, position: Int) {
        val artist = items[position]
        val shapeType = if (forceCircular) ArtistProfile.SHAPE_CIRCLE else (artist.shapeType % 3)
        holder.bind(artist, shapeType, position) { avatarView ->
            onArtistClick(artist, avatarView)
        }
    }

    override fun getItemCount(): Int = items.size

    class ArtistViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val artistItemRoot: View = itemView.findViewById(R.id.artistItemRoot)
        private val ivArtistAvatar: ShapeableImageView = itemView.findViewById(R.id.ivArtistAvatar)
        private val tvArtistName: TextView = itemView.findViewById(R.id.tvArtistName)

        fun bind(
            artist: ArtistProfile,
            shapeType: Int,
            position: Int,
            onClick: (avatarView: View) -> Unit,
        ) {
            val density = itemView.resources.displayMetrics.density
            tvArtistName.text = artist.name
            ivArtistAvatar.transitionName = "artist_avatar_transition_$position"

            when (shapeType) {
                ArtistProfile.SHAPE_ROUNDED_SQUARE -> {
                    ivArtistAvatar.shapeAppearanceModel = ShapeAppearanceModel.builder()
                        .setAllCorners(CornerFamily.ROUNDED, 24f * density)
                        .build()
                    ivArtistAvatar.strokeWidth = 0f
                    ivArtistAvatar.strokeColor = null
                    ivArtistAvatar.setContentPadding(0, 0, 0, 0)
                }
                ArtistProfile.SHAPE_BORDERED_CIRCLE -> {
                    ivArtistAvatar.shapeAppearanceModel = ShapeAppearanceModel.builder()
                        .setAllCorners(CornerFamily.ROUNDED, 0f)
                        .setAllCornerSizes(RelativeCornerSize(0.5f))
                        .build()
                    ivArtistAvatar.strokeWidth = 2.5f * density
                    ivArtistAvatar.strokeColor = ColorStateList.valueOf(Color.WHITE)
                    val pad = (3 * density).toInt()
                    ivArtistAvatar.setContentPadding(pad, pad, pad, pad)
                }
                else -> {
                    ivArtistAvatar.shapeAppearanceModel = ShapeAppearanceModel.builder()
                        .setAllCorners(CornerFamily.ROUNDED, 0f)
                        .setAllCornerSizes(RelativeCornerSize(0.5f))
                        .build()
                    ivArtistAvatar.strokeWidth = 0f
                    ivArtistAvatar.strokeColor = null
                    ivArtistAvatar.setContentPadding(0, 0, 0, 0)
                }
            }

            ivArtistAvatar.load(artist.avatarUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }

            artistItemRoot.setOnClickListener {
                onClick(ivArtistAvatar)
            }
        }
    }
}
