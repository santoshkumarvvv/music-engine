package com.mikasa.music.discovery

import com.iride.innertube.pages.ArtistPage
import com.mikasa.music.db.entities.Album
import com.mikasa.music.db.entities.Artist

/** Local history and remote artist pages consumed by the common album recommender. */
interface AlbumRecommendationsDataSource {
    suspend fun mostPlayedAlbums(fromTimeStamp: Long, limit: Int, toTimeStamp: Long): List<Album>
    suspend fun mostPlayedArtists(fromTimeStamp: Long, limit: Int, toTimeStamp: Long): List<Artist>
    suspend fun artist(id: String): ArtistPage?
}
