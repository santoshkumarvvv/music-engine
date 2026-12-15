package com.metrolist.innertube.data.remote

import androidx.compose.ui.graphics.Color
import com.metrolist.innertube.InnerTubeEngine
import com.metrolist.innertubex.pages.SearchFilter
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * StarSound GenreArtworkRepository ported with Mikasa Pure Black + Crimson-harmonized accents
 * and live InnerTubeEngine playlist artwork resolution.
 */
object GenreArtworkRepository {
    private val cache = ConcurrentHashMap<String, GenreArtwork>()

    val defaultGenres: List<GenreArtwork> = listOf(
        GenreArtwork("pop", "Pop", null, Color(0xFFE50914), "pop top hits playlist"),
        GenreArtwork("hiphop", "Hip-Hop", null, Color(0xFFD91624), "hip hop rap hits playlist"),
        GenreArtwork("chill", "Chill", null, Color(0xFFB31222), "chill lofi beats playlist"),
        GenreArtwork("workout", "Workout", null, Color(0xFFFF2A35), "workout gym energy playlist"),
        GenreArtwork("romantic", "Romance", null, Color(0xFFCC101C), "romantic love songs playlist"),
        GenreArtwork("focus", "Focus", null, Color(0xFF8F0B14), "focus deep work instrumental playlist"),
        GenreArtwork("party", "Party", null, Color(0xFFFF3B45), "party club dance hits playlist"),
        GenreArtwork("indie", "Indie", null, Color(0xFFC41E3A), "indie alternative essentials playlist"),
        GenreArtwork("bollywood", "Bollywood", null, Color(0xFFE50914), "bollywood trending hits playlist"),
        GenreArtwork("electronic", "Electronic", null, Color(0xFFA80710), "electronic house edm playlist"),
        GenreArtwork("rnb", "R&B & Soul", null, Color(0xFFD11A2A), "rnb soul hits playlist"),
        GenreArtwork("sleep", "Sleep", null, Color(0xFF7A0A12), "sleep ambient calm playlist"),
    )

    suspend fun resolveGenreArtwork(genre: GenreArtwork): GenreArtwork = withContext(Dispatchers.IO) {
        cache[genre.genreKey]?.let { return@withContext it }
        val thumb = runCatching {
            InnerTubeEngine.search(genre.browseQuery, filter = SearchFilter.COMMUNITY_PLAYLISTS)
                .albums.firstOrNull()?.artworkUrl
        }.getOrNull()
        val resolved = genre.copy(artworkUrl = thumb ?: genre.artworkUrl)
        cache[genre.genreKey] = resolved
        resolved
    }
}
