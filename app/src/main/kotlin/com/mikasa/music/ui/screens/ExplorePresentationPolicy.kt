package com.mikasa.music.ui.screens

import com.iride.innertube.models.SongItem
import com.iride.innertube.pages.ChartsPage

/** Keep the same server heading lookup and song-only projection used by Android Explore. */
fun ChartsPage.topMusicVideoSongs(): List<SongItem>? =
    sections
        .find { it.title == "Top music videos" }
        ?.items
        ?.filterIsInstance<SongItem>()
