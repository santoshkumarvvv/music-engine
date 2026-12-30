

package com.mikasa.music.discovery

import com.iride.innertube.YouTube
import com.iride.innertube.models.SongItem
import com.iride.innertube.models.WatchEndpoint
import com.mikasa.music.db.MusicDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Collections

/**
 * Builds the weekly "Discovery Weekly" mix: songs the user hasn't heard yet, picked for
 * compatibility with their taste. There's no audio-feature data (tempo/energy/production) in
 * this app, so the similarity signal is YouTube's own per-song radio/related mix — it already
 * encodes style/mood/tempo/production far better than a hand-rolled heuristic would.
 */
class DiscoveryWeeklyGenerator(
    private val database: MusicDatabase,
) {
    suspend fun generate(
        hideExplicit: Boolean,
        hideVideoSongs: Boolean,
        seed: Long,
        previouslyGeneratedIds: Set<String> = emptySet(),
    ): List<SongItem> = coroutineScope {
        val likedSongs = database.likedSongsByCreateDateAsc().first()
        val recentlyPlayed = database.mostPlayedSongs(fromTimeStamp = 0L, limit = 60).first()
        val historyPool = (likedSongs + recentlyPlayed).distinctBy { it.id }

        val excludedIds = database.allPlayedSongIds().toSet() +
            historyPool.map { it.id }.toSet() +
            previouslyGeneratedIds

        val toleratesViral = DiscoveryWeeklyPolicy.toleratesViral(historyPool.map { it.title })

        val candidates = Collections.synchronizedList(mutableListOf<SongItem>())

        val historySeedIds = historyPool.shuffled().take(DiscoveryWeeklyPolicy.SEED_COUNT).map { it.id }
        collectCandidates(historySeedIds, excludedIds, hideExplicit, hideVideoSongs, toleratesViral, candidates)

        var homePool = emptyList<SongItem>()
        if (candidates.size < DiscoveryWeeklyPolicy.MIN_CANDIDATES) {
            homePool = fetchHomeSongs()
            val triedSeedIds = historySeedIds.toSet()
            collectCandidates(
                homePool.map { it.id }
                    .filterNot { it in triedSeedIds || it in excludedIds }
                    .shuffled()
                    .take(DiscoveryWeeklyPolicy.SEED_COUNT),
                excludedIds + candidates.map { it.id }.toSet(),
                hideExplicit,
                hideVideoSongs,
                toleratesViral,
                candidates,
            )
        }

        if (candidates.size < DiscoveryWeeklyPolicy.TARGET_SIZE) {
            val candidateIdSet = candidates.map { it.id }.toSet()
            candidates.addAll(
                DiscoveryWeeklyPolicy.eligibleSongs(
                    homePool,
                    excludedIds + candidateIdSet,
                    hideExplicit,
                    hideVideoSongs,
                    toleratesViral,
                ).take(DiscoveryWeeklyPolicy.TARGET_SIZE - candidates.size),
            )
        }

        DiscoveryWeeklyPolicy.rankAndLimit(candidates, seed)
    }

    private suspend fun fetchHomeSongs(): List<SongItem> =
        YouTube.home().getOrNull()
            ?.sections.orEmpty()
            .flatMap { it.items }
            .filterIsInstance<SongItem>()
            .distinctBy { it.id }

    private suspend fun collectCandidates(
        seedIds: List<String>,
        excludedIds: Set<String>,
        hideExplicit: Boolean,
        hideVideoSongs: Boolean,
        toleratesViral: Boolean,
        candidates: MutableList<SongItem>,
    ) = coroutineScope {
        seedIds.map { videoId ->
            launch(Dispatchers.IO) {
                val nextResult = YouTube.next(WatchEndpoint(videoId = videoId))
                val endpoint = nextResult.getOrNull()?.relatedEndpoint
                    ?: run {
                        nextResult.exceptionOrNull()?.let { Timber.tag("DiscoveryWeekly").w(it, "next() failed for seed $videoId") }
                        return@launch
                    }
                val relatedResult = YouTube.related(endpoint)
                val related = relatedResult.getOrNull()?.songs
                    ?: run {
                        relatedResult.exceptionOrNull()?.let { Timber.tag("DiscoveryWeekly").w(it, "related() failed for seed $videoId") }
                        return@launch
                    }
                related
                    .let { DiscoveryWeeklyPolicy.eligibleSongs(it, excludedIds, hideExplicit, hideVideoSongs, toleratesViral) }
                    .shuffled()
                    .take(DiscoveryWeeklyPolicy.PER_SEED_CANDIDATES)
                    .let { candidates.addAll(it) }
            }
        }.forEach { it.join() }
    }
}
