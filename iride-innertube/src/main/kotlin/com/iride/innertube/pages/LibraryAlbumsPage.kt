package com.iride.innertube.pages

import com.iride.innertube.models.Album
import com.iride.innertube.models.AlbumItem
import com.iride.innertube.models.Artist
import com.iride.innertube.models.ArtistItem
import com.iride.innertube.models.MusicResponsiveListItemRenderer
import com.iride.innertube.models.MusicTwoRowItemRenderer
import com.iride.innertube.models.PlaylistItem
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.YTItem
import com.iride.innertube.models.oddElements
import com.iride.innertube.utils.parseTime

data class LibraryAlbumsPage(
    val albums: List<AlbumItem>,
    val continuation: String?,
) {
    companion object {
        fun fromMusicTwoRowItemRenderer(renderer: MusicTwoRowItemRenderer): AlbumItem? {
            return AlbumItem(
                        browseId = renderer.navigationEndpoint.browseEndpoint?.browseId ?: return null,
                        playlistId = renderer.thumbnailOverlay?.musicItemThumbnailOverlayRenderer?.content
                            ?.musicPlayButtonRenderer?.playNavigationEndpoint
                            ?.watchPlaylistEndpoint?.playlistId ?: return null,
                        title = renderer.title.runs?.firstOrNull()?.text ?: return null,
                        artists = null,
                        year = renderer.subtitle?.runs?.lastOrNull()?.text?.toIntOrNull(),
                        thumbnail = renderer.thumbnailRenderer.musicThumbnailRenderer?.getThumbnailUrl() ?: return null,
                        explicit = renderer.subtitleBadges?.find {
                            it.musicInlineBadgeRenderer?.icon?.iconType == "MUSIC_EXPLICIT_BADGE"
                        } != null
                    )
        }
    }
}
