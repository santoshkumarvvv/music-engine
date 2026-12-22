package com.metrolist.innertube

import android.media.AudioManager
import androidx.media3.common.C
import androidx.media3.common.Player
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class TransitionState {
    IDLE,
    PRELOADING,
    PREPARING_STANDBY,
    STANDBY_READY,
    CROSSFADING,
    COMMITTING,
    RECOVERING,
}

enum class RepeatMode {
    OFF,
    ONE,
    ALL,
}

interface PlayerAdapter {
    val id: String
    val playbackState: Int
    val playWhenReady: Boolean
    val isPlaying: Boolean
    val playbackSuppressionReason: Int
    val currentPosition: Long
    val duration: Long
    val currentMediaId: String?
    var volume: Float

    fun setMediaItem(track: TrackItem, stream: ResolvedStream)
    fun prepare(playWhenReady: Boolean)
    fun play()
    fun pause()
    fun stop()
    fun clearMediaItems()
    fun seekTo(positionMs: Long)
}

interface StreamResolverAdapter {
    suspend fun resolve(videoId: String, trackTitle: String): ResolvedStream
    fun invalidateCachedStream(videoId: String)
    fun isStreamExpired(stream: ResolvedStream, wallClockMs: Long): Boolean
    fun averageResolveLatencyMs(): Long
}

data class PlaybackDiagnosticEvent(
    val transitionId: String,
    val event: String,
    val currentTrackId: String?,
    val nextTrackId: String?,
    val timestampMs: Long,
    val detail: String = "",
)

interface PlaybackHostCallbacks {
    fun onUiStateChanged(state: PlayerUiState)
    fun onActivePlayerCommitted(player: PlayerAdapter)
    fun onSyncServicePlayback()
    fun onRequestAudioFocus()
    fun onShowError(message: String, cause: Throwable? = null)
    fun onDiagnostic(event: PlaybackDiagnosticEvent)
}

class PlaybackEngineCoordinator(
    private val playerA: PlayerAdapter,
    private val playerB: PlayerAdapter,
    private val resolver: StreamResolverAdapter,
    private val host: PlaybackHostCallbacks,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
    private val clockMs: () -> Long,
    private val wallClockMs: () -> Long,
) {
    companion object {
        const val CROSSFADE_DURATION_MS = 3_000L
        const val CROSSFADE_STEPS = 45
        const val CROSSFADE_WINDOW_MS = CROSSFADE_DURATION_MS + 150L
        const val MIN_TRACK_DURATION_FOR_CROSSFADE_MS = 8_000L
        const val STANDBY_PREPARE_TIMEOUT_MS = 15_000L
        const val STANDBY_BUFFER_SAFETY_MARGIN_MS = 4_000L
        const val MIN_PRELOAD_LEAD_MS = 10_000L
        const val MAX_PRELOAD_LEAD_MS = 25_000L
        const val UNKNOWN_DURATION_PRELOAD_POS_MS = 5_000L
        const val PROGRESS_TICK_INTERVAL_MS = 100L
        const val READY_AUDIBILITY_WAIT_MAX_MS = 320L
        const val READY_AUDIBILITY_POLL_MS = 16L
        const val MAX_CONSECUTIVE_FAILURES = 3
        const val DUCK_VOLUME_FACTOR = 0.25f
    }

    private data class NextTarget(
        val queueIndex: Int,
        val switchSectionIndex: Int?,
        val switchSectionTracks: List<TrackItem>?,
        val track: TrackItem,
        val sourceInstanceKey: String,
    )

    private data class PendingPreload(
        val transitionId: String,
        val generation: Long,
        val target: NextTarget,
        val preloadStartMs: Long,
        var resolved: ResolvedStream? = null,
        var resolverCompletedMs: Long = 0L,
        var standbyPrepareStartMs: Long = 0L,
        var standbyReadyAtMs: Long = 0L,
        var standbyReadySignal: CompletableDeferred<Boolean>? = null,
        var standbyHasError: Boolean = false,
    )

    var transitionState: TransitionState = TransitionState.IDLE
        private set

    var activePlayer: PlayerAdapter = playerA
        private set

    var standbyPlayer: PlayerAdapter = playerB
        private set

    var repeatMode: RepeatMode = RepeatMode.ALL
        private set

    var shuffleEnabled: Boolean = false
        private set

    var currentQueueIndex: Int = -1
        private set

    private val playbackQueue = mutableListOf<TrackItem>()
    private val homeSectionsQueue = mutableListOf<List<TrackItem>>()
    private var currentHomeSectionIndex: Int = 0
    private var cachedHomeTracks: List<TrackItem> = emptyList()

    private var currentUiState = PlayerUiState()
    private var currentTrack: TrackItem? = null
    private var isResolvingActiveTrack: Boolean = false
    private var isPausedByUser: Boolean = false
    private var transitionGeneration: Long = 0L
    private var transitionSequence: Long = 0L
    private var consecutiveFailures: Int = 0
    private var preloadFailedForSourceKey: String? = null
    private var crossfadeTriggeredForSourceKey: String? = null

    private var duckFactor: Float = 1f
    private var activeBaseVolume: Float = 1f
    private var standbyBaseVolume: Float = 0f

    private var streamResolveJob: Job? = null
    private var preloadJob: Job? = null
    private var crossfadeJob: Job? = null
    private var progressTickerJob: Job? = null
    private var pendingPreload: PendingPreload? = null

    fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            while (isActive) {
                tickProgressOnce()
                delay(PROGRESS_TICK_INTERVAL_MS)
            }
        }
    }

    fun stopTickerAndJobs() {
        progressTickerJob?.cancel()
        progressTickerJob = null
        cancelAllTransitions("coordinator_stopped")
        streamResolveJob?.cancel()
        streamResolveJob = null
    }

    /** Exposed for deterministic virtual-time unit testing alongside startProgressTicker(). */
    internal fun tickProgressOnce() {
        val player = activePlayer
        val track = currentTrack ?: return
        val pos = player.currentPosition.coerceAtLeast(0L)
        val rawDur = player.duration
        val durKnown = rawDur != C.TIME_UNSET && rawDur > 0L
        val effectiveDur = if (durKnown) rawDur else parseTrackDurationMs(track.duration)

        if (transitionState != TransitionState.COMMITTING) {
            emitUiState(
                currentUiState.copy(
                    positionMs = pos,
                    durationMs = if (durKnown) rawDur else effectiveDur,
                    isPlaying = player.isPlaying,
                )
            )
        }

        if (!player.isPlaying || isPausedByUser || isResolvingActiveTrack) {
            return
        }

        val sourceKey = currentSourceInstanceKey(track) ?: return

        // 1) Predictive Preload Scheduling
        if (transitionState == TransitionState.IDLE && preloadFailedForSourceKey != sourceKey) {
            val leadMs = computePreloadLeadMs()
            val shouldPreload = when {
                effectiveDur > 0L -> {
                    val remaining = effectiveDur - pos
                    remaining <= leadMs || (effectiveDur <= leadMs && pos >= 1_000L)
                }
                else -> pos >= UNKNOWN_DURATION_PRELOAD_POS_MS
            }
            if (shouldPreload) {
                val target = peekNextTarget(sourceKey)
                if (target != null) {
                    startPredictivePreload(target)
                }
            }
        }

        // 2) READY-Verified Crossfade Trigger
        if (transitionState == TransitionState.STANDBY_READY &&
            crossfadeTriggeredForSourceKey != sourceKey &&
            effectiveDur >= MIN_TRACK_DURATION_FOR_CROSSFADE_MS
        ) {
            val remainingMs = effectiveDur - pos
            if (remainingMs in 1L..CROSSFADE_WINDOW_MS) {
                maybeStartCrossfade(remainingMs, sourceKey)
            }
        }
    }

    fun updateHomeCache(
        tracks: List<TrackItem>,
        sections: List<List<TrackItem>> = emptyList(),
    ) {
        if (tracks.isNotEmpty()) {
            cachedHomeTracks = tracks.toList()
        }
        val nonEmptySections = sections.filter { it.isNotEmpty() }.map { it.toList() }
        if (nonEmptySections.isNotEmpty()) {
            homeSectionsQueue.clear()
            homeSectionsQueue.addAll(nonEmptySections)
            currentHomeSectionIndex = 0
        } else if (tracks.isNotEmpty() && homeSectionsQueue.isEmpty()) {
            homeSectionsQueue.add(tracks.toList())
            currentHomeSectionIndex = 0
        }
    }

    fun setRepeatMode(mode: RepeatMode) {
        if (repeatMode == mode) return
        repeatMode = mode
        invalidatePreloadAndStandby("repeat_mode_changed:$mode")
    }

    fun setShuffleEnabled(enabled: Boolean) {
        if (shuffleEnabled == enabled) return
        shuffleEnabled = enabled
        if (enabled && playbackQueue.size > 2) {
            val active = currentTrack ?: playbackQueue.getOrNull(currentQueueIndex)
            val rest = playbackQueue.filterIndexed { idx, _ -> idx != currentQueueIndex }.shuffled()
            playbackQueue.clear()
            if (active != null) {
                playbackQueue.add(active)
                playbackQueue.addAll(rest)
                currentQueueIndex = 0
            } else {
                playbackQueue.addAll(rest)
            }
            emitUiState(currentUiState.copy(queueIndex = currentQueueIndex, queueSize = playbackQueue.size))
        }
        invalidatePreloadAndStandby("shuffle_changed:$enabled")
    }

    fun playQueue(tracks: List<TrackItem>, startIndex: Int, sectionIndex: Int = -1) {
        if (tracks.isEmpty() || startIndex !in tracks.indices) return
        if (sectionIndex >= 0) {
            currentHomeSectionIndex = sectionIndex
        }
        consecutiveFailures = 0
        playbackQueue.clear()
        playbackQueue.addAll(tracks)
        playTrackAtIndex(startIndex)
    }

    fun enqueuePlayNext(track: TrackItem) {
        if (playbackQueue.isEmpty()) {
            playQueue(listOf(track), 0)
            return
        }
        val insertIndex = (currentQueueIndex + 1).coerceIn(0, playbackQueue.size)
        playbackQueue.add(insertIndex, track)
        emitUiState(currentUiState.copy(queueSize = playbackQueue.size))
        invalidatePreloadAndStandby("queue_enqueue_next")
    }

    fun togglePlayPause() {
        val player = activePlayer
        if (player.isPlaying) {
            pausePlayback()
        } else {
            isPausedByUser = false
            host.onRequestAudioFocus()
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            applyActiveVolume(1f)
            player.play()
            emitUiState(currentUiState.copy(isPlaying = player.isPlaying || player.playWhenReady))
            host.onSyncServicePlayback()
        }
    }

    fun pausePlayback() {
        isPausedByUser = true
        if (transitionState == TransitionState.CROSSFADING) {
            abortCrossfadeForPause()
        } else if (transitionState == TransitionState.PRELOADING || transitionState == TransitionState.PREPARING_STANDBY) {
            // Keep STANDBY_READY parked cleanly if already buffered; cancel still-loading preload to save bandwidth
            invalidatePreloadAndStandby("paused_during_preload")
        }
        activePlayer.pause()
        applyActiveVolume(1f)
        emitUiState(currentUiState.copy(isPlaying = false))
        host.onSyncServicePlayback()
    }

    fun stopPlayback() {
        isPausedByUser = true
        transitionGeneration++
        cancelAllTransitions("stopped_by_user")
        streamResolveJob?.cancel()
        streamResolveJob = null
        isResolvingActiveTrack = false
        activePlayer.stop()
        activePlayer.clearMediaItems()
        applyActiveVolume(1f)
        standbyPlayer.stop()
        standbyPlayer.clearMediaItems()
        applyStandbyVolume(0f)
        emitUiState(currentUiState.copy(isPlaying = false, isBuffering = false, positionMs = 0L))
        host.onSyncServicePlayback()
    }

    fun playNextInQueue(autoAdvance: Boolean = false) {
        if (!autoAdvance) {
            consecutiveFailures = 0
        }
        if (autoAdvance && repeatMode == RepeatMode.ONE && currentTrack != null) {
            transitionGeneration++
            cancelAllTransitions("repeat_one_restart")
            isPausedByUser = false
            applyActiveVolume(1f)
            activePlayer.seekTo(0L)
            activePlayer.play()
            return
        }
        if (playbackQueue.isEmpty()) {
            startNextHomeSection()
            return
        }
        val nextIndex = currentQueueIndex + 1
        if (nextIndex in playbackQueue.indices) {
            if (!autoAdvance && canFastCommitReadyStandby(nextIndex, null)) {
                commitReadyStandby("manual_next_instant_commit")
                return
            }
            playTrackAtIndex(nextIndex)
        } else {
            val wrapped = startNextHomeSection()
            if (!wrapped) {
                if (repeatMode == RepeatMode.ALL || (!autoAdvance && playbackQueue.size > 1)) {
                    if (!autoAdvance && canFastCommitReadyStandby(0, null)) {
                        commitReadyStandby("manual_next_wrap_instant_commit")
                        return
                    }
                    playTrackAtIndex(0)
                } else {
                    emitUiState(currentUiState.copy(isPlaying = false, isBuffering = false))
                }
            }
        }
    }

    fun playPreviousInQueue() {
        if (playbackQueue.isEmpty()) return
        consecutiveFailures = 0
        val player = activePlayer
        if (player.currentPosition > 3_000L) {
            if (transitionState == TransitionState.CROSSFADING) {
                abortCrossfadeForSeek()
            }
            player.seekTo(0L)
            return
        }
        val prevIndex = if (currentQueueIndex > 0) currentQueueIndex - 1 else playbackQueue.lastIndex
        playTrackAtIndex(prevIndex)
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceAtLeast(0L)
        if (transitionState == TransitionState.CROSSFADING) {
            abortCrossfadeForSeek()
        }
        crossfadeTriggeredForSourceKey = null
        activePlayer.seekTo(clamped)
        emitUiState(currentUiState.copy(positionMs = clamped))
    }

    fun onAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pausePlayback()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                duckFactor = DUCK_VOLUME_FACTOR
                refreshPlayerVolumes()
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                duckFactor = 1f
                refreshPlayerVolumes()
            }
        }
    }

    fun onPlayerIsPlayingChanged(owner: PlayerAdapter, isPlaying: Boolean) {
        if (owner !== activePlayer) return
        if (transitionState == TransitionState.COMMITTING) return
        emitUiState(currentUiState.copy(isPlaying = isPlaying))
        host.onSyncServicePlayback()
    }

    fun onMediaItemTransition(owner: PlayerAdapter, @Suppress("UNUSED_PARAMETER") mediaId: String?, reason: Int) {
        if (owner !== activePlayer) return
        if (transitionState == TransitionState.CROSSFADING ||
            transitionState == TransitionState.COMMITTING
        ) {
            log(
                transitionId = pendingPreload?.transitionId ?: "T-0",
                event = "MEDIA_ITEM_TRANSITION_CONSUMED",
                detail = "reason=$reason state=$transitionState",
            )
            return
        }
        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && !isResolvingActiveTrack) {
            handleNaturalTrackEnd()
        }
    }

    fun onPlaybackStateChanged(owner: PlayerAdapter, playbackState: Int) {
        if (owner === standbyPlayer) {
            if (transitionState == TransitionState.PREPARING_STANDBY) {
                val pending = pendingPreload
                if (pending != null &&
                    pending.generation == transitionGeneration &&
                    owner.currentMediaId == pending.target.track.videoId
                ) {
                    if (playbackState == Player.STATE_READY) {
                        pending.standbyReadySignal?.complete(true)
                    } else if (playbackState == Player.STATE_ENDED) {
                        pending.standbyHasError = true
                        pending.standbyReadySignal?.complete(false)
                    }
                }
            }
            return
        }

        if (owner !== activePlayer) return

        when (playbackState) {
            Player.STATE_BUFFERING -> {
                emitUiState(currentUiState.copy(isBuffering = true))
            }
            Player.STATE_READY -> {
                consecutiveFailures = 0
                val rawDur = owner.duration
                val resolvedDur = if (rawDur != C.TIME_UNSET && rawDur > 0L) {
                    rawDur
                } else {
                    currentTrack?.duration?.let(::parseTrackDurationMs) ?: 0L
                }
                emitUiState(
                    currentUiState.copy(
                        isBuffering = false,
                        durationMs = resolvedDur,
                    )
                )
                host.onSyncServicePlayback()
            }
            Player.STATE_ENDED -> {
                handleNaturalTrackEnd()
            }
            Player.STATE_IDLE -> {
                emitUiState(currentUiState.copy(isBuffering = false))
            }
        }
    }

    fun onPlayerError(owner: PlayerAdapter, errorCodeName: String, errorCode: Int, errorMessage: String?) {
        if (owner === standbyPlayer) {
            val pending = pendingPreload
            log(
                transitionId = pending?.transitionId ?: "T-0",
                event = "STANDBY_PLAYER_ERROR",
                nextTrackId = pending?.target?.track?.videoId,
                detail = "$errorCodeName($errorCode): $errorMessage",
            )
            pending?.target?.track?.videoId?.let { resolver.invalidateCachedStream(it) }
            if (pending != null) {
                pending.standbyHasError = true
                pending.standbyReadySignal?.complete(false)
            }
            if (transitionState == TransitionState.CROSSFADING) {
                recoverFailedCrossfade("standby_error_during_crossfade:$errorCodeName")
            } else if (transitionState == TransitionState.PREPARING_STANDBY ||
                transitionState == TransitionState.STANDBY_READY
            ) {
                recoverFailedPreload("standby_error:$errorCodeName")
            }
            return
        }

        if (owner !== activePlayer) return

        val track = currentTrack
        val trackTitle = track?.title ?: "Track"
        val errorMsg = "$trackTitle — ExoPlayer $errorCodeName ($errorCode): $errorMessage"
        track?.videoId?.let { resolver.invalidateCachedStream(it) }
        log(
            transitionId = "ACTIVE",
            event = "ACTIVE_PLAYER_ERROR",
            currentTrackId = track?.videoId,
            detail = errorMsg,
        )
        host.onShowError(errorMsg)

        if (transitionState == TransitionState.CROSSFADING) {
            // Active outgoing errored mid-fade; if standby is already ready & playing cleanly, commit standby
            val pending = pendingPreload
            if (pending != null &&
                standbyPlayer.playbackState == Player.STATE_READY &&
                standbyPlayer.currentMediaId == pending.target.track.videoId &&
                !pending.standbyHasError
            ) {
                commitCrossfadeOwnership("outgoing_error_mid_fade")
                return
            }
            recoverFailedCrossfade("outgoing_error_no_ready_standby")
        }

        emitUiState(currentUiState.copy(isBuffering = false, isPlaying = false))
        consecutiveFailures++
        if (consecutiveFailures < MAX_CONSECUTIVE_FAILURES && !isPausedByUser) {
            playNextInQueue(autoAdvance = true)
        } else {
            log("ACTIVE", "ERROR_AUTO_SKIP_HALTED", currentTrackId = track?.videoId, detail = "failures=$consecutiveFailures")
        }
    }

    private fun handleNaturalTrackEnd() {
        if (isResolvingActiveTrack) return

        when (transitionState) {
            TransitionState.CROSSFADING -> {
                // Outgoing finished near the tail of the ramp; commit incoming immediately if valid
                val pending = pendingPreload
                if (pending != null &&
                    standbyPlayer.playbackState == Player.STATE_READY &&
                    standbyPlayer.currentMediaId == pending.target.track.videoId &&
                    !pending.standbyHasError
                ) {
                    crossfadeJob?.cancel()
                    crossfadeJob = null
                    commitCrossfadeOwnership("outgoing_ended_during_ramp")
                } else {
                    recoverFailedCrossfade("outgoing_ended_incoming_not_ready")
                    playNextInQueue(autoAdvance = true)
                }
            }
            TransitionState.COMMITTING -> Unit
            TransitionState.STANDBY_READY -> {
                // Instant zero-network handoff to the already-prepared standby player!
                if (!isPausedByUser) {
                    commitReadyStandby("outgoing_ended_standby_ready")
                }
            }
            TransitionState.PRELOADING,
            TransitionState.PREPARING_STANDBY,
            TransitionState.RECOVERING,
            TransitionState.IDLE -> {
                // Standby was not ready yet; cancel standby and fall back to normal playNextInQueue
                // (InnerTubeEngine deduplicates any in-flight stream request safely!)
                if (transitionState != TransitionState.IDLE) {
                    invalidatePreloadAndStandby("outgoing_ended_before_standby_ready")
                }
                emitUiState(currentUiState.copy(isPlaying = false, isBuffering = false))
                playNextInQueue(autoAdvance = true)
            }
        }
    }

    private fun playTrackAtIndex(index: Int) {
        if (index !in playbackQueue.indices) return

        val gen = ++transitionGeneration
        cancelAllTransitions("play_track_at_index:$index")
        streamResolveJob?.cancel()

        currentQueueIndex = index
        val track = playbackQueue[index]
        currentTrack = track
        isPausedByUser = false
        isResolvingActiveTrack = true
        preloadFailedForSourceKey = null
        crossfadeTriggeredForSourceKey = null

        standbyPlayer.stop()
        standbyPlayer.clearMediaItems()
        applyStandbyVolume(0f)

        activePlayer.stop()
        activePlayer.clearMediaItems()
        applyActiveVolume(1f)

        emitUiState(
            PlayerUiState(
                currentTrack = track,
                isPlaying = false,
                isBuffering = true,
                positionMs = 0L,
                durationMs = parseTrackDurationMs(track.duration),
                queueIndex = index,
                queueSize = playbackQueue.size,
            )
        )
        host.onSyncServicePlayback()

        var launchedJob: Job? = null
        launchedJob = scope.launch(start = CoroutineStart.LAZY) {
            try {
                val resolved = withContext(ioDispatcher) {
                    resolver.resolve(track.videoId, track.title)
                }
                if (gen != transitionGeneration) {
                    log("T-DIRECT", "STALE_DIRECT_RESOLVE_DISCARDED", nextTrackId = track.videoId)
                    return@launch
                }

                host.onRequestAudioFocus()
                val player = activePlayer
                applyActiveVolume(1f)
                player.setMediaItem(track, resolved)
                player.prepare(playWhenReady = true)
                player.play()
                host.onActivePlayerCommitted(player)
                host.onSyncServicePlayback()
                consecutiveFailures = 0
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (gen != transitionGeneration) return@launch
                val msg = "${track.title} — Stream resolve failed: ${e.message}"
                host.onShowError(msg, e)
                emitUiState(currentUiState.copy(isBuffering = false, isPlaying = false))
                consecutiveFailures++
                if (consecutiveFailures < MAX_CONSECUTIVE_FAILURES && playbackQueue.size > 1) {
                    val nextFallback = if (index + 1 < playbackQueue.size) index + 1 else 0
                    if (nextFallback != index) {
                        playTrackAtIndex(nextFallback)
                    }
                }
            } finally {
                if (gen == transitionGeneration && currentCoroutineContext()[Job] === launchedJob) {
                    isResolvingActiveTrack = false
                }
            }
        }
        streamResolveJob = launchedJob
        launchedJob.start()
    }

    private fun startNextHomeSection(): Boolean {
        if (homeSectionsQueue.isEmpty()) {
            val fallback = cachedHomeTracks
            if (fallback.isEmpty()) return false
            playbackQueue.clear()
            playbackQueue.addAll(fallback)
            playTrackAtIndex(0)
            return true
        }
        currentHomeSectionIndex = (currentHomeSectionIndex + 1) % homeSectionsQueue.size
        val nextSectionTracks = homeSectionsQueue[currentHomeSectionIndex]
        if (nextSectionTracks.isEmpty()) return false
        playbackQueue.clear()
        playbackQueue.addAll(nextSectionTracks)
        playTrackAtIndex(0)
        return true
    }

    private fun peekNextTarget(sourceInstanceKey: String): NextTarget? {
        if (repeatMode == RepeatMode.ONE) return null

        if (playbackQueue.isNotEmpty()) {
            val nextIdx = currentQueueIndex + 1
            if (nextIdx in playbackQueue.indices) {
                return NextTarget(
                    queueIndex = nextIdx,
                    switchSectionIndex = null,
                    switchSectionTracks = null,
                    track = playbackQueue[nextIdx],
                    sourceInstanceKey = sourceInstanceKey,
                )
            }
        }
        if (homeSectionsQueue.isNotEmpty()) {
            val nextSecIdx = (currentHomeSectionIndex + 1) % homeSectionsQueue.size
            val sec = homeSectionsQueue[nextSecIdx]
            if (sec.isNotEmpty()) {
                return NextTarget(
                    queueIndex = 0,
                    switchSectionIndex = nextSecIdx,
                    switchSectionTracks = sec,
                    track = sec[0],
                    sourceInstanceKey = sourceInstanceKey,
                )
            }
        } else if (cachedHomeTracks.isNotEmpty() && playbackQueue.isEmpty()) {
            return NextTarget(
                queueIndex = 0,
                switchSectionIndex = null,
                switchSectionTracks = cachedHomeTracks,
                track = cachedHomeTracks[0],
                sourceInstanceKey = sourceInstanceKey,
            )
        }
        if (repeatMode == RepeatMode.ALL && playbackQueue.isNotEmpty()) {
            return NextTarget(
                queueIndex = 0,
                switchSectionIndex = null,
                switchSectionTracks = null,
                track = playbackQueue[0],
                sourceInstanceKey = sourceInstanceKey,
            )
        }
        return null
    }

    private fun startPredictivePreload(target: NextTarget) {
        val existing = pendingPreload
        if (transitionState in setOf(
                TransitionState.PRELOADING,
                TransitionState.PREPARING_STANDBY,
                TransitionState.STANDBY_READY,
            ) &&
            existing != null &&
            existing.target.sourceInstanceKey == target.sourceInstanceKey &&
            existing.target.track.videoId == target.track.videoId &&
            existing.target.queueIndex == target.queueIndex
        ) {
            return
        }

        val gen = transitionGeneration
        val tid = "T-${++transitionSequence}"
        val startMs = clockMs()
        val pending = PendingPreload(
            transitionId = tid,
            generation = gen,
            target = target,
            preloadStartMs = startMs,
        )
        pendingPreload = pending
        transitionState = TransitionState.PRELOADING

        log(
            transitionId = tid,
            event = "PRELOAD_START",
            currentTrackId = currentTrack?.videoId,
            nextTrackId = target.track.videoId,
            detail = "queueIndex=${target.queueIndex}",
        )

        preloadJob?.cancel()
        var launchedJob: Job? = null
        launchedJob = scope.launch(start = CoroutineStart.LAZY) {
            try {
                val resolved = withContext(ioDispatcher) {
                    resolver.resolve(target.track.videoId, target.track.title)
                }
                val resolveDoneMs = clockMs()
                if (gen != transitionGeneration ||
                    transitionState != TransitionState.PRELOADING ||
                    pendingPreload !== pending
                ) {
                    log(
                        transitionId = tid,
                        event = "STALE_PRELOAD_DISCARDED",
                        currentTrackId = currentTrack?.videoId,
                        nextTrackId = target.track.videoId,
                    )
                    return@launch
                }

                if (resolver.isStreamExpired(resolved, wallClockMs())) {
                    resolver.invalidateCachedStream(target.track.videoId)
                    log(
                        transitionId = tid,
                        event = "PRELOAD_STREAM_EXPIRED",
                        currentTrackId = currentTrack?.videoId,
                        nextTrackId = target.track.videoId,
                    )
                    recoverFailedPreload("resolved_stream_expired", target.sourceInstanceKey)
                    return@launch
                }

                pending.resolved = resolved
                pending.resolverCompletedMs = resolveDoneMs
                log(
                    transitionId = tid,
                    event = "RESOLVE_COMPLETE",
                    currentTrackId = currentTrack?.videoId,
                    nextTrackId = target.track.videoId,
                    detail = "resolveMs=${resolveDoneMs - startMs}",
                )

                val readySignal = CompletableDeferred<Boolean>()
                pending.standbyReadySignal = readySignal
                pending.standbyPrepareStartMs = clockMs()
                transitionState = TransitionState.PREPARING_STANDBY

                log(
                    transitionId = tid,
                    event = "STANDBY_PREPARE_START",
                    currentTrackId = currentTrack?.videoId,
                    nextTrackId = target.track.videoId,
                )

                val standby = standbyPlayer
                standby.stop()
                standby.clearMediaItems()
                applyStandbyVolume(0f)
                standby.setMediaItem(target.track, resolved)
                standby.prepare(playWhenReady = false)

                if (standby.playbackState == Player.STATE_READY &&
                    standby.currentMediaId == target.track.videoId
                ) {
                    readySignal.complete(true)
                }

                val isReady = withTimeoutOrNull(STANDBY_PREPARE_TIMEOUT_MS) {
                    readySignal.await()
                }

                if (gen != transitionGeneration ||
                    transitionState != TransitionState.PREPARING_STANDBY ||
                    pendingPreload !== pending
                ) {
                    return@launch
                }

                if (isReady != true ||
                    standby.playbackState != Player.STATE_READY ||
                    standby.currentMediaId != target.track.videoId ||
                    pending.standbyHasError
                ) {
                    val reason = if (isReady == null) "standby_prepare_timeout_${STANDBY_PREPARE_TIMEOUT_MS}ms" else "standby_prepare_failed"
                    recoverFailedPreload(reason, target.sourceInstanceKey)
                    return@launch
                }

                pending.standbyReadyAtMs = clockMs()
                transitionState = TransitionState.STANDBY_READY
                log(
                    transitionId = tid,
                    event = "STANDBY_READY",
                    currentTrackId = currentTrack?.videoId,
                    nextTrackId = target.track.videoId,
                    detail = "prepareMs=${pending.standbyReadyAtMs - pending.standbyPrepareStartMs}",
                )
            } catch (e: Exception) {
                if (e is CancellationException) {
                    log(
                        transitionId = tid,
                        event = "PRELOAD_CANCELLED",
                        currentTrackId = currentTrack?.videoId,
                        nextTrackId = target.track.videoId,
                    )
                    throw e
                }
                if (gen == transitionGeneration && pendingPreload === pending) {
                    recoverFailedPreload("resolve_error:${e.message}", target.sourceInstanceKey)
                }
            } finally {
                if (currentCoroutineContext()[Job] === launchedJob) {
                    preloadJob = null
                }
            }
        }
        preloadJob = launchedJob
        launchedJob.start()
    }

    private fun maybeStartCrossfade(remainingMs: Long, sourceKey: String) {
        val pending = pendingPreload ?: return
        if (transitionState != TransitionState.STANDBY_READY) return
        if (pending.generation != transitionGeneration) return
        val incoming = standbyPlayer
        val outgoing = activePlayer
        val resolved = pending.resolved ?: return

        if (!outgoing.isPlaying || isPausedByUser) return
        if (incoming.playbackState != Player.STATE_READY) return
        if (incoming.currentMediaId != pending.target.track.videoId) return
        if (pending.standbyHasError) return
        if (resolver.isStreamExpired(resolved, wallClockMs())) {
            resolver.invalidateCachedStream(pending.target.track.videoId)
            recoverFailedPreload("standby_stream_expired_before_fade", sourceKey)
            return
        }

        crossfadeTriggeredForSourceKey = sourceKey
        val gen = transitionGeneration
        val tid = pending.transitionId
        val fadeDurationMs = remainingMs.coerceIn(750L, CROSSFADE_DURATION_MS)
        val stepIntervalMs = (fadeDurationMs / CROSSFADE_STEPS).coerceAtLeast(16L)

        transitionState = TransitionState.CROSSFADING
        log(
            transitionId = tid,
            event = "CROSSFADE_START",
            currentTrackId = currentTrack?.videoId,
            nextTrackId = pending.target.track.videoId,
            detail = "fadeDurationMs=$fadeDurationMs remainingMs=$remainingMs",
        )

        crossfadeJob?.cancel()
        var launchedJob: Job? = null
        launchedJob = scope.launch(start = CoroutineStart.LAZY) {
            try {
                host.onRequestAudioFocus()
                applyStandbyVolume(0f)
                incoming.play()

                // Verify incoming actually entered audible/playing state without suppression before fading outgoing down
                var audibilityWaitedMs = 0L
                while (incoming.playWhenReady &&
                    !incoming.isPlaying &&
                    incoming.playbackState == Player.STATE_READY &&
                    incoming.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE &&
                    audibilityWaitedMs < READY_AUDIBILITY_WAIT_MAX_MS
                ) {
                    delay(READY_AUDIBILITY_POLL_MS)
                    audibilityWaitedMs += READY_AUDIBILITY_POLL_MS
                }

                if (gen != transitionGeneration || transitionState != TransitionState.CROSSFADING) {
                    return@launch
                }

                if (incoming.playbackState != Player.STATE_READY ||
                    pending.standbyHasError ||
                    !incoming.isPlaying
                ) {
                    recoverFailedCrossfade("incoming_not_audible_before_ramp")
                    return@launch
                }

                val rampStartMs = clockMs()
                while (true) {
                    if (gen != transitionGeneration || transitionState != TransitionState.CROSSFADING) {
                        return@launch
                    }
                    if (incoming.playbackState != Player.STATE_READY || pending.standbyHasError) {
                        recoverFailedCrossfade("incoming_lost_ready_mid_ramp")
                        return@launch
                    }
                    if (outgoing.playbackState == Player.STATE_ENDED) {
                        // Outgoing ended naturally just before ramp finished; commit immediately
                        break
                    }

                    val elapsed = (clockMs() - rampStartMs).coerceAtLeast(0L)
                    val progress = (elapsed.toFloat() / fadeDurationMs.toFloat()).coerceIn(0f, 1f)

                    // Equal-power constant-power curve: sin²(θ) + cos²(θ) = 1 prevents the -3 dB mid-fade dip
                    val incomingGain = sin(progress * PI.toFloat() / 2f).coerceIn(0f, 1f)
                    val outgoingGain = cos(progress * PI.toFloat() / 2f).coerceIn(0f, 1f)

                    applyStandbyVolume(incomingGain)
                    applyActiveVolume(outgoingGain)

                    if (progress >= 1f) {
                        break
                    }
                    delay(stepIntervalMs)
                }

                if (gen == transitionGeneration && transitionState == TransitionState.CROSSFADING) {
                    commitCrossfadeOwnership("ramp_complete")
                }
            } catch (e: CancellationException) {
                log(
                    transitionId = tid,
                    event = "CROSSFADE_CANCELLED",
                    currentTrackId = currentTrack?.videoId,
                    nextTrackId = pending.target.track.videoId,
                )
                throw e
            } catch (e: Exception) {
                if (gen == transitionGeneration && transitionState == TransitionState.CROSSFADING) {
                    recoverFailedCrossfade("ramp_exception:${e.message}")
                }
            } finally {
                if (currentCoroutineContext()[Job] === launchedJob) {
                    crossfadeJob = null
                }
            }
        }
        crossfadeJob = launchedJob
        launchedJob.start()
    }

    private fun canFastCommitReadyStandby(targetQueueIndex: Int, switchTracks: List<TrackItem>?): Boolean {
        val pending = pendingPreload ?: return false
        if (transitionState != TransitionState.STANDBY_READY) return false
        if (pending.generation != transitionGeneration) return false
        if (pending.standbyHasError) return false
        if (pending.target.queueIndex != targetQueueIndex) return false
        if (switchTracks != null && pending.target.switchSectionTracks != switchTracks) return false
        if (standbyPlayer.playbackState != Player.STATE_READY) return false
        if (standbyPlayer.currentMediaId != pending.target.track.videoId) return false
        val resolved = pending.resolved ?: return false
        return !resolver.isStreamExpired(resolved, wallClockMs())
    }

    private fun commitReadyStandby(reason: String) {
        val pending = pendingPreload ?: return
        val incoming = standbyPlayer
        val outgoing = activePlayer
        if (incoming.playbackState != Player.STATE_READY || pending.standbyHasError) {
            recoverFailedPreload("commit_ready_standby_invalid_state")
            playNextInQueue(autoAdvance = false)
            return
        }
        transitionState = TransitionState.COMMITTING
        host.onRequestAudioFocus()
        applyStandbyVolume(1f)
        incoming.play()
        finalizeOwnershipSwap(pending, outgoing, incoming, reason)
    }

    private fun commitCrossfadeOwnership(reason: String) {
        val pending = pendingPreload
        if (pending == null || transitionState != TransitionState.CROSSFADING) {
            transitionState = TransitionState.IDLE
            return
        }
        val incoming = standbyPlayer
        val outgoing = activePlayer
        if (incoming.playbackState != Player.STATE_READY ||
            incoming.currentMediaId != pending.target.track.videoId ||
            pending.standbyHasError
        ) {
            recoverFailedCrossfade("commit_invalid_incoming")
            return
        }
        transitionState = TransitionState.COMMITTING
        log(
            transitionId = pending.transitionId,
            event = "CROSSFADE_COMPLETE",
            currentTrackId = currentTrack?.videoId,
            nextTrackId = pending.target.track.videoId,
            detail = reason,
        )
        finalizeOwnershipSwap(pending, outgoing, incoming, reason)
    }

    private fun finalizeOwnershipSwap(
        pending: PendingPreload,
        outgoing: PlayerAdapter,
        incoming: PlayerAdapter,
        reason: String,
    ) {
        val target = pending.target
        if (target.switchSectionTracks != null && target.switchSectionTracks.isNotEmpty()) {
            playbackQueue.clear()
            playbackQueue.addAll(target.switchSectionTracks)
        }
        if (target.switchSectionIndex != null) {
            currentHomeSectionIndex = target.switchSectionIndex
        }
        currentQueueIndex = target.queueIndex
        currentTrack = target.track
        crossfadeTriggeredForSourceKey = null
        preloadFailedForSourceKey = null
        consecutiveFailures = 0

        // 1) Set incoming full active gain before pointer swap
        activeBaseVolume = 1f
        standbyBaseVolume = 0f
        incoming.volume = (1f * duckFactor).coerceIn(0f, 1f)

        // 2) Atomic pointer swap
        activePlayer = incoming
        standbyPlayer = outgoing

        val rawDur = incoming.duration
        val durMs = if (rawDur != C.TIME_UNSET && rawDur > 0L) rawDur else parseTrackDurationMs(target.track.duration)
        emitUiState(
            PlayerUiState(
                currentTrack = target.track,
                isPlaying = incoming.isPlaying || incoming.playWhenReady,
                isBuffering = incoming.playbackState == Player.STATE_BUFFERING,
                positionMs = incoming.currentPosition.coerceAtLeast(0L),
                durationMs = durMs,
                queueIndex = target.queueIndex,
                queueSize = playbackQueue.size,
            )
        )

        // 3) Rebind MediaSession & sync notification on the newly authoritative player
        host.onActivePlayerCommitted(incoming)
        host.onSyncServicePlayback()
        log(
            transitionId = pending.transitionId,
            event = "OWNERSHIP_COMMIT",
            currentTrackId = target.track.videoId,
            nextTrackId = null,
            detail = "active=${incoming.id} reason=$reason",
        )

        // 4) Stop and clear obsolete outgoing player AFTER ownership commit
        outgoing.stop()
        outgoing.clearMediaItems()
        outgoing.volume = 1f

        pendingPreload = null
        transitionState = TransitionState.IDLE
    }

    private fun recoverFailedPreload(reason: String, failedSourceKey: String? = null) {
        val pending = pendingPreload
        transitionState = TransitionState.RECOVERING
        log(
            transitionId = pending?.transitionId ?: "T-0",
            event = "PRELOAD_RECOVERY",
            currentTrackId = currentTrack?.videoId,
            nextTrackId = pending?.target?.track?.videoId,
            detail = reason,
        )
        standbyPlayer.stop()
        standbyPlayer.clearMediaItems()
        applyStandbyVolume(0f)
        if (failedSourceKey != null) {
            preloadFailedForSourceKey = failedSourceKey
        }
        pendingPreload = null
        // Active outgoing player keeps playing uninterrupted!
        applyActiveVolume(1f)
        transitionState = TransitionState.IDLE
    }

    private fun recoverFailedCrossfade(reason: String) {
        val pending = pendingPreload
        transitionState = TransitionState.RECOVERING
        log(
            transitionId = pending?.transitionId ?: "T-0",
            event = "CROSSFADE_RECOVERY",
            currentTrackId = currentTrack?.videoId,
            nextTrackId = pending?.target?.track?.videoId,
            detail = reason,
        )
        crossfadeJob?.cancel()
        crossfadeJob = null
        standbyPlayer.stop()
        standbyPlayer.clearMediaItems()
        applyStandbyVolume(0f)
        applyActiveVolume(1f)
        pending?.target?.sourceInstanceKey?.let { preloadFailedForSourceKey = it }
        pendingPreload = null
        transitionState = TransitionState.IDLE
    }

    private fun abortCrossfadeForPause() {
        val pending = pendingPreload
        crossfadeJob?.cancel()
        crossfadeJob = null
        // Park standby cleanly at 0ms while keeping outgoing authoritative at full gain
        standbyPlayer.pause()
        standbyPlayer.seekTo(0L)
        applyStandbyVolume(0f)
        applyActiveVolume(1f)
        crossfadeTriggeredForSourceKey = null
        transitionState = if (pending != null && standbyPlayer.playbackState == Player.STATE_READY) {
            TransitionState.STANDBY_READY
        } else {
            pendingPreload = null
            TransitionState.IDLE
        }
        log(
            transitionId = pending?.transitionId ?: "T-0",
            event = "CROSSFADE_ABORTED_PAUSE",
            currentTrackId = currentTrack?.videoId,
            nextTrackId = pending?.target?.track?.videoId,
            detail = "state=$transitionState",
        )
    }

    private fun abortCrossfadeForSeek() {
        val pending = pendingPreload
        crossfadeJob?.cancel()
        crossfadeJob = null
        standbyPlayer.pause()
        standbyPlayer.seekTo(0L)
        applyStandbyVolume(0f)
        applyActiveVolume(1f)
        transitionState = if (pending != null && standbyPlayer.playbackState == Player.STATE_READY) {
            TransitionState.STANDBY_READY
        } else {
            pendingPreload = null
            TransitionState.IDLE
        }
    }

    private fun invalidatePreloadAndStandby(reason: String) {
        val pending = pendingPreload
        if (pending != null) {
            log(
                transitionId = pending.transitionId,
                event = "PRELOAD_INVALIDATED",
                currentTrackId = currentTrack?.videoId,
                nextTrackId = pending.target.track.videoId,
                detail = reason,
            )
        }
        transitionGeneration++
        preloadJob?.cancel()
        preloadJob = null
        crossfadeJob?.cancel()
        crossfadeJob = null
        pending?.standbyReadySignal?.cancel()
        standbyPlayer.stop()
        standbyPlayer.clearMediaItems()
        applyStandbyVolume(0f)
        applyActiveVolume(1f)
        pendingPreload = null
        crossfadeTriggeredForSourceKey = null
        preloadFailedForSourceKey = null
        transitionState = TransitionState.IDLE
    }

    private fun cancelAllTransitions(reason: String) {
        val pending = pendingPreload
        if (pending != null || transitionState != TransitionState.IDLE) {
            log(
                transitionId = pending?.transitionId ?: "T-0",
                event = "TRANSITIONS_CANCELLED",
                currentTrackId = currentTrack?.videoId,
                nextTrackId = pending?.target?.track?.videoId,
                detail = reason,
            )
        }
        preloadJob?.cancel()
        preloadJob = null
        crossfadeJob?.cancel()
        crossfadeJob = null
        pending?.standbyReadySignal?.cancel()
        pendingPreload = null
        crossfadeTriggeredForSourceKey = null
        applyStandbyVolume(0f)
        applyActiveVolume(1f)
        transitionState = TransitionState.IDLE
    }

    private fun computePreloadLeadMs(): Long {
        val latency = resolver.averageResolveLatencyMs().coerceIn(1_000L, 12_000L)
        return (CROSSFADE_DURATION_MS + latency + STANDBY_BUFFER_SAFETY_MARGIN_MS)
            .coerceIn(MIN_PRELOAD_LEAD_MS, MAX_PRELOAD_LEAD_MS)
    }

    private fun currentSourceInstanceKey(track: TrackItem): String? =
        if (currentQueueIndex >= 0) "$currentQueueIndex:${track.videoId}" else null

    private fun applyActiveVolume(baseGain: Float) {
        activeBaseVolume = baseGain.coerceIn(0f, 1f)
        activePlayer.volume = (activeBaseVolume * duckFactor).coerceIn(0f, 1f)
    }

    private fun applyStandbyVolume(baseGain: Float) {
        standbyBaseVolume = baseGain.coerceIn(0f, 1f)
        standbyPlayer.volume = (standbyBaseVolume * duckFactor).coerceIn(0f, 1f)
    }

    private fun refreshPlayerVolumes() {
        activePlayer.volume = (activeBaseVolume * duckFactor).coerceIn(0f, 1f)
        standbyPlayer.volume = (standbyBaseVolume * duckFactor).coerceIn(0f, 1f)
    }

    private fun emitUiState(state: PlayerUiState) {
        currentUiState = state
        host.onUiStateChanged(state)
    }

    private fun log(
        transitionId: String,
        event: String,
        currentTrackId: String? = currentTrack?.videoId,
        nextTrackId: String? = pendingPreload?.target?.track?.videoId,
        detail: String = "",
    ) {
        host.onDiagnostic(
            PlaybackDiagnosticEvent(
                transitionId = transitionId,
                event = event,
                currentTrackId = currentTrackId,
                nextTrackId = nextTrackId,
                timestampMs = clockMs(),
                detail = detail,
            )
        )
    }

    private fun parseTrackDurationMs(raw: String): Long {
        val parts = raw.trim().split(":")
        return when (parts.size) {
            2 -> {
                val m = parts[0].toLongOrNull() ?: return 0L
                val s = parts[1].toLongOrNull() ?: return 0L
                (m * 60L + s) * 1000L
            }
            3 -> {
                val h = parts[0].toLongOrNull() ?: return 0L
                val m = parts[1].toLongOrNull() ?: return 0L
                val s = parts[2].toLongOrNull() ?: return 0L
                (h * 3600L + m * 60L + s) * 1000L
            }
            else -> 0L
        }
    }
}
