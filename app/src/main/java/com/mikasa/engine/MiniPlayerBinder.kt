package com.mikasa.engine

import com.mikasa.music.R

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import coil.load
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MiniPlayerBinder(
    rootView: View,
    lifecycleOwner: LifecycleOwner,
) {
    private val miniPlayerRoot: View = rootView.findViewById(R.id.miniPlayerRoot)
    private val ivMiniThumb: ImageView = rootView.findViewById(R.id.ivMiniThumb)
    private val tvMiniTitle: TextView = rootView.findViewById(R.id.tvMiniTitle)
    private val tvMiniArtist: TextView = rootView.findViewById(R.id.tvMiniArtist)
    private val btnMiniStar: ImageButton = rootView.findViewById(R.id.btnMiniStar)
    private val btnMiniPlayPause: ImageButton = rootView.findViewById(R.id.btnMiniPlayPause)
    private val pbMiniBuffering: ProgressBar = rootView.findViewById(R.id.pbMiniBuffering)
    private val btnMiniNext: ImageButton = rootView.findViewById(R.id.btnMiniNext)
    private val tvMiniCurrentTime: TextView = rootView.findViewById(R.id.tvMiniCurrentTime)
    private val miniSeekBar: SeekBar = rootView.findViewById(R.id.miniSeekBar)
    private val tvMiniTotalTime: TextView = rootView.findViewById(R.id.tvMiniTotalTime)

    private var lastLoadedThumbUrl: String? = null
    private var isUserSeeking: Boolean = false

    init {
        btnMiniPlayPause.setOnClickListener {
            MusicPlayerController.togglePlayPause()
        }

        btnMiniNext.setOnClickListener {
            MusicPlayerController.playNextInQueue(autoAdvance = false)
        }

        btnMiniStar.setOnClickListener {
            val activeTrack = MusicPlayerController.playerState.value.currentTrack ?: return@setOnClickListener
            val starred = MusicPlayerController.toggleStarTrack(activeTrack)
            Toast.makeText(
                rootView.context,
                if (starred) "Added to Starred" else "Removed from Starred",
                Toast.LENGTH_SHORT
            ).show()
        }

        miniSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val dur = MusicPlayerController.playerState.value.durationMs
                    if (dur > 0L) {
                        val targetMs = (progress / 1000.0 * dur).toLong()
                        tvMiniCurrentTime.text = formatDurationMs(targetMs)
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
                val dur = MusicPlayerController.playerState.value.durationMs
                if (dur > 0L) {
                    val targetMs = ((seekBar?.progress ?: 0) / 1000.0 * dur).toLong()
                    MusicPlayerController.seekTo(targetMs)
                }
            }
        })

        lifecycleOwner.lifecycleScope.launch {
            combine(
                MusicPlayerController.playerState,
                MusicPlayerController.starredTracks,
            ) { state, starredList ->
                state to starredList
            }.collect { (state, starredList) ->
                render(state, starredList)
            }
        }
    }

    private fun render(state: PlayerUiState, starredList: List<TrackItem>) {
        val track = state.currentTrack
        if (track == null) {
            miniPlayerRoot.visibility = View.GONE
            return
        }

        miniPlayerRoot.visibility = View.VISIBLE
        tvMiniTitle.text = track.title
        tvMiniArtist.text = track.artist

        if (lastLoadedThumbUrl != track.thumbnail) {
            lastLoadedThumbUrl = track.thumbnail
            ivMiniThumb.load(track.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_music_note_gold)
                error(R.drawable.ic_music_note_gold)
            }
        }

        val isStarred = starredList.any { it.videoId == track.videoId }
        btnMiniStar.setImageResource(
            if (isStarred) R.drawable.ic_star_filled_gold else R.drawable.ic_star_outline
        )

        if (state.isBuffering) {
            pbMiniBuffering.visibility = View.VISIBLE
            btnMiniPlayPause.setImageDrawable(null)
        } else {
            pbMiniBuffering.visibility = View.GONE
            btnMiniPlayPause.setImageResource(
                if (state.isPlaying) R.drawable.ic_pause_black else R.drawable.ic_play_black
            )
        }

        if (!isUserSeeking) {
            tvMiniCurrentTime.text = formatDurationMs(state.positionMs)
            val totalLabel = if (state.durationMs > 0L) {
                formatDurationMs(state.durationMs)
            } else if (track.duration != "--:--") {
                track.duration
            } else {
                "0:00"
            }
            tvMiniTotalTime.text = totalLabel
            if (state.durationMs > 0L) {
                val progress = ((state.positionMs.toDouble() / state.durationMs.toDouble()) * 1000.0)
                    .toInt()
                    .coerceIn(0, 1000)
                miniSeekBar.progress = progress
            } else {
                miniSeekBar.progress = 0
            }
        }
    }
}
