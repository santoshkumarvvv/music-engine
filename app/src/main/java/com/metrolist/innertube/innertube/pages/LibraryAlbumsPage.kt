package com.metrolist.innertube.innertube.pages

import com.metrolist.innertube.innertube.models.Album
import com.metrolist.innertube.innertube.models.AlbumItem
import com.metrolist.innertube.innertube.models.Artist
import com.metrolist.innertube.innertube.models.ArtistItem
import com.metrolist.innertube.innertube.models.MusicResponsiveListItemRenderer
import com.metrolist.innertube.innertube.models.MusicTwoRowItemRenderer
import com.metrolist.innertube.innertube.models.PlaylistItem
import com.metrolist.innertube.innertube.models.SongItem
import com.metrolist.innertube.innertube.models.YTItem
import com.metrolist.innertube.innertube.models.oddElements
import com.metrolist.innertube.innertube.utils.parseTime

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
