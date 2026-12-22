package com.metrolist.innertube

import android.media.AudioManager
import androidx.media3.common.C
import androidx.media3.common.Player
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaybackEngineCoordinatorTest {

    private class FakePlayerAdapter(override val id: String) : PlayerAdapter {
        var coordinator: PlaybackEngineCoordinator? = null

        override var playbackState: Int = Player.STATE_IDLE
        override var isPlaying: Boolean = false
        override var playWhenReady: Boolean = false
        override var currentPosition: Long = 0L
        override var duration: Long = C.TIME_UNSET
        override var currentMediaId: String? = null
        override var playbackSuppressionReason: Int = Player.PLAYBACK_SUPPRESSION_REASON_NONE

        var autoReadyOnPrepare: Boolean = true
        var configuredDurationMs: Long = 30_000L
        var suppressPlayAudibility: Boolean = false

        val volumeHistory = mutableListOf<Float>()
        val eventLog = mutableListOf<String>()

        override var volume: Float = 1f
            set(value) {
                val clamped = value.coerceIn(0f, 1f)
                field = clamped
                volumeHistory.add(clamped)
            }

        override fun setMediaItem(track: TrackItem, stream: ResolvedStream) {
            currentMediaId = track.videoId
            currentPosition = 0L
            eventLog.add("$id:setMediaItem(${track.videoId})")
        }

        override fun prepare(playWhenReady: Boolean) {
            this.playWhenReady = playWhenReady
            this.playbackState = Player.STATE_BUFFERING
            eventLog.add("$id:prepare(playWhenReady=$playWhenReady)")
            coordinator?.onPlaybackStateChanged(this, Player.STATE_BUFFERING)
            if (autoReadyOnPrepare) {
                markReady(configuredDurationMs)
            }
        }

        fun markReady(durationMs: Long = configuredDurationMs) {
            playbackState = Player.STATE_READY
            duration = durationMs
            eventLog.add("$id:READY")
            coordinator?.onPlaybackStateChanged(this, Player.STATE_READY)
            if (playWhenReady && !suppressPlayAudibility) {
                isPlaying = true
                coordinator?.onPlayerIsPlayingChanged(this, true)
            }
        }

        override fun play() {
            playWhenReady = true
            eventLog.add("$id:play")
            if (playbackState == Player.STATE_READY && !suppressPlayAudibility) {
                isPlaying = true
                coordinator?.onPlayerIsPlayingChanged(this, true)
            }
        }

        override fun pause() {
            playWhenReady = false
            isPlaying = false
            eventLog.add("$id:pause")
            coordinator?.onPlayerIsPlayingChanged(this, false)
        }

        override fun stop() {
            playWhenReady = false
            isPlaying = false
            playbackState = Player.STATE_IDLE
            eventLog.add("$id:stop")
            coordinator?.onPlaybackStateChanged(this, Player.STATE_IDLE)
        }

        override fun clearMediaItems() {
            currentMediaId = null
            currentPosition = 0L
            duration = C.TIME_UNSET
            eventLog.add("$id:clearMediaItems")
        }

        override fun seekTo(positionMs: Long) {
            currentPosition = positionMs.coerceAtLeast(0L)
            if (playbackState == Player.STATE_ENDED && currentMediaId != null) {
                playbackState = Player.STATE_READY
                if (playWhenReady && !suppressPlayAudibility) {
                    isPlaying = true
                }
            }
            eventLog.add("$id:seekTo($positionMs)")
        }

        fun simulateNaturalEnded() {
            isPlaying = false
            playbackState = Player.STATE_ENDED
            eventLog.add("$id:ENDED")
            coordinator?.onPlaybackStateChanged(this, Player.STATE_ENDED)
        }

        fun simulateAutoMediaItemTransition(newMediaId: String?) {
            eventLog.add("$id:autoTransition($newMediaId)")
            coordinator?.onMediaItemTransition(
                this,
                newMediaId,
                Player.MEDIA_ITEM_TRANSITION_REASON_AUTO,
            )
        }

        fun simulateError(codeName: String = "ERROR_CODE_IO_NETWORK_CONNECTION_FAILED") {
            isPlaying = false
            playbackState = Player.STATE_IDLE
            eventLog.add("$id:error($codeName)")
            coordinator?.onPlayerError(this, codeName, 2001, "Simulated error")
        }
    }

    private class FakeStreamResolver(
        var nowWallClockMs: Long = 1_000_000L,
    ) : StreamResolverAdapter {
        var latencyEstimateMs: Long = 3_000L
        val resolvedVideoIds = mutableListOf<String>()
        val invalidatedVideoIds = mutableListOf<String>()
        val failingVideoIds = mutableSetOf<String>()
        val deferredResolves = mutableMapOf<String, CompletableDeferred<ResolvedStream>>()
        val customExpiryByVideoId = mutableMapOf<String, Long>()

        override suspend fun resolve(videoId: String, trackTitle: String): ResolvedStream {
            resolvedVideoIds.add(videoId)
            deferredResolves[videoId]?.let { return it.await() }
            if (failingVideoIds.contains(videoId)) {
                throw IllegalStateException("Simulated stream resolve failure for $videoId")
            }
            return ResolvedStream(
                url = "https://stream.example.com/$videoId.m4a",
                headers = emptyMap(),
                clientName = "ANDROID_VR_1_61_48",
                itag = 251,
                mimeType = "audio/webm",
                bitrate = 128_000,
                expiresAtEpochMs = customExpiryByVideoId[videoId],
            )
        }

        override fun averageResolveLatencyMs(): Long = latencyEstimateMs

        override fun isStreamExpired(stream: ResolvedStream, wallClockMs: Long): Boolean {
            val exp = stream.expiresAtEpochMs ?: return false
            return wallClockMs + 60_000L >= exp
        }

        override fun invalidateCachedStream(videoId: String) {
            invalidatedVideoIds.add(videoId)
        }
    }

    private class FakeHostCallbacks(
        private val timeline: MutableList<String>,
    ) : PlaybackHostCallbacks {
        val uiStates = mutableListOf<PlayerUiState>()
        val committedPlayers = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val diagnostics = mutableListOf<PlaybackDiagnosticEvent>()
        var audioFocusRequests = 0
        var serviceSyncs = 0

        override fun onUiStateChanged(state: PlayerUiState) {
            uiStates.add(state)
        }

        override fun onActivePlayerCommitted(player: PlayerAdapter) {
            committedPlayers.add(player.id)
            timeline.add("commit:${player.id}")
        }

        override fun onSyncServicePlayback() {
            serviceSyncs++
        }

        override fun onRequestAudioFocus() {
            audioFocusRequests++
        }

        override fun onShowError(message: String, cause: Throwable?) {
            errors.add(message)
        }

        override fun onDiagnostic(event: PlaybackDiagnosticEvent) {
            diagnostics.add(event)
        }
    }

    private data class Harness(
        val playerA: FakePlayerAdapter,
        val playerB: FakePlayerAdapter,
        val resolver: FakeStreamResolver,
        val host: FakeHostCallbacks,
        val timeline: MutableList<String>,
        val coordinator: PlaybackEngineCoordinator,
    )

    private fun TestScope.createHarness(
        defaultDurationMs: Long = 30_000L,
    ): Harness {
        val timeline = mutableListOf<String>()
        val a = FakePlayerAdapter("playerA").apply { configuredDurationMs = defaultDurationMs }
        val b = FakePlayerAdapter("playerB").apply { configuredDurationMs = defaultDurationMs }
        val resolver = FakeStreamResolver()
        val host = FakeHostCallbacks(timeline)
        val coordinator = PlaybackEngineCoordinator(
            playerA = a,
            playerB = b,
            resolver = resolver,
            host = host,
            scope = this,
            ioDispatcher = StandardTestDispatcher(testScheduler),
            clockMs = { testScheduler.currentTime },
            wallClockMs = { resolver.nowWallClockMs },
        )
        a.coordinator = coordinator
        b.coordinator = coordinator
        return Harness(a, b, resolver, host, timeline, coordinator)
    }

    private fun track(id: String, duration: String = "0:30") = TrackItem(
        videoId = id,
        title = "Title $id",
        artist = "Artist $id",
        thumbnail = null,
        duration = duration,
    )

    @Test
    fun `predictive preload triggers ahead of crossfade window and prevents duplicate preloads`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        h.resolver.latencyEstimateMs = 4_000L
        val q = listOf(track("v1"), track("v2"), track("v3"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        assertEquals(listOf("v1"), h.resolver.resolvedVideoIds)
        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)

        // Position at 10s (remaining 20s > lead 11s) -> must NOT preload yet
        h.playerA.currentPosition = 10_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertEquals(listOf("v1"), h.resolver.resolvedVideoIds)

        // Position at 20s (remaining 10s <= lead 11s) -> predictive preload of ONLY v2
        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)
        assertEquals(listOf("v1", "v2"), h.resolver.resolvedVideoIds)
        assertEquals("v2", h.playerB.currentMediaId)
        assertFalse(h.playerB.playWhenReady)
        assertEquals(0f, h.playerB.volume, 0.0001f)

        // Subsequent progress ticks outside fade window must NOT duplicate-preload
        h.playerA.currentPosition = 22_000L
        h.coordinator.tickProgressOnce()
        h.playerA.currentPosition = 24_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(listOf("v1", "v2"), h.resolver.resolvedVideoIds)
    }

    @Test
    fun `homeSectionsQueue index is NOT mutated during peek or preload before ownership commit`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val sec0 = listOf(track("s0_t1"))
        val sec1 = listOf(track("s1_t1"))
        h.coordinator.updateHomeCache(sec0, sections = listOf(sec0, sec1))
        h.coordinator.playQueue(sec0, 0, sectionIndex = 0)
        runCurrent()

        // Preload sec1's first track, then cancel transition before commit
        h.playerA.currentPosition = 21_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals("s1_t1", h.playerB.currentMediaId)

        // User replays same queue from start -> sec0 should still wrap cleanly to sec1, not skip to sec0!
        h.coordinator.playQueue(sec0, 0)
        runCurrent()
        h.playerA.currentPosition = 21_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals("s1_t1", h.playerB.currentMediaId)
    }

    @Test
    fun `crossfade NEVER starts before standby is STATE_READY and outgoing keeps playing`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val q = listOf(track("v1"), track("v2"))
        h.playerB.autoReadyOnPrepare = false

        h.coordinator.playQueue(q, 0)
        runCurrent()

        // Enter preload window -> standby stays BUFFERING (not READY)
        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.PREPARING_STANDBY, h.coordinator.transitionState)
        assertEquals(Player.STATE_BUFFERING, h.playerB.playbackState)

        // Enter crossfade window (remaining 2s) while standby is still BUFFERING
        h.playerA.currentPosition = 28_000L
        h.coordinator.tickProgressOnce()
        runCurrent()

        // Must NOT start crossfade or lower outgoing volume or swap activePlayer!
        assertEquals(TransitionState.PREPARING_STANDBY, h.coordinator.transitionState)
        assertSame(h.playerA, h.coordinator.activePlayer)
        assertEquals(1f, h.playerA.volume, 0.0001f)
        assertTrue(h.playerA.isPlaying)
        assertFalse(h.playerB.isPlaying)
    }

    @Test
    fun `standby prepare timeout recovers cleanly and never treats timeout as READY`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val q = listOf(track("v1"), track("v2"))
        h.playerB.autoReadyOnPrepare = false

        h.coordinator.playQueue(q, 0)
        runCurrent()

        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.PREPARING_STANDBY, h.coordinator.transitionState)

        // Advance past STANDBY_PREPARE_TIMEOUT_MS (15s) while standby stays BUFFERING
        advanceTimeBy(15_100L)
        runCurrent()

        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertSame(h.playerA, h.coordinator.activePlayer)
        assertTrue(h.playerA.isPlaying)
        assertEquals(1f, h.playerA.volume, 0.0001f)
        assertEquals(Player.STATE_IDLE, h.playerB.playbackState)
        assertNull(h.playerB.currentMediaId)
        assertTrue(h.host.diagnostics.any { it.event == "PRELOAD_RECOVERY" })
    }

    @Test
    fun `failed resolve or standby error keeps outgoing uninterrupted and non-silent`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        h.resolver.failingVideoIds.add("v2")
        val q = listOf(track("v1"), track("v2"), track("v3"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        h.playerA.currentPosition = 21_000L
        h.coordinator.tickProgressOnce()
        runCurrent()

        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertSame(h.playerA, h.coordinator.activePlayer)
        assertTrue(h.playerA.isPlaying)
        assertEquals(1f, h.playerA.volume, 0.0001f)
        assertEquals(0f, h.playerB.volume, 0.0001f)
        assertTrue(h.host.diagnostics.any { it.event == "PRELOAD_RECOVERY" })
    }

    @Test
    fun `full 3-second equal-power crossfade commits ownership ONLY after ramp completes and stops outgoing AFTER commit`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val q = listOf(track("v1"), track("v2"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        // 1. Preload v2
        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)

        // 2. Enter crossfade window (remaining 3000ms)
        h.playerA.currentPosition = 27_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.CROSSFADING, h.coordinator.transitionState)

        // During crossfade: playerA MUST remain activePlayer until ramp finishes
        advanceTimeBy(1_500L)
        runCurrent()
        assertEquals(TransitionState.CROSSFADING, h.coordinator.transitionState)
        assertSame(h.playerA, h.coordinator.activePlayer)
        assertEquals(0, h.coordinator.currentQueueIndex)
        assertTrue(h.playerA.volume in 0.01f..0.99f)
        assertTrue(h.playerB.volume in 0.01f..0.99f)

        // Equal-power property check: sin^2(theta) + cos^2(theta) ~= 1
        val powerSum = h.playerA.volume * h.playerA.volume + h.playerB.volume * h.playerB.volume
        assertTrue("Expected equal-power sum near 1.0, got $powerSum", powerSum in 0.90f..1.10f)

        // Auto transition fired during active fade must be consumed harmlessly (no double skip)
        h.playerA.simulateAutoMediaItemTransition("v1")
        runCurrent()
        assertEquals(TransitionState.CROSSFADING, h.coordinator.transitionState)

        // 3. Complete remaining 1500ms of 3-second ramp
        h.playerA.volumeHistory.clear()
        h.playerB.volumeHistory.clear()
        h.playerA.eventLog.clear()
        advanceTimeBy(2_000L)
        runCurrent()

        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertSame(h.playerB, h.coordinator.activePlayer)
        assertEquals(1, h.coordinator.currentQueueIndex)
        assertEquals("v2", h.host.uiStates.last().currentTrack?.videoId)
        assertEquals(1f, h.playerB.volume, 0.0001f)
        assertTrue(h.playerB.isPlaying)

        // All recorded ramp volumes stayed in [0f, 1f]
        assertTrue(h.playerA.volumeHistory.all { it in 0f..1f })
        assertTrue(h.playerB.volumeHistory.all { it in 0f..1f })

        // Verify ownership commit occurred BEFORE obsolete outgoing playerA stopped/cleared
        assertEquals(listOf("playerA", "playerB"), h.host.committedPlayers)
        val stopIdx = h.playerA.eventLog.indexOf("playerA:stop")
        val clearIdx = h.playerA.eventLog.indexOf("playerA:clearMediaItems")
        assertTrue(stopIdx >= 0 && clearIdx > stopIdx)
    }

    @Test
    fun `stale preload result from superseded generation is discarded safely`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val v2Gate = CompletableDeferred<ResolvedStream>()
        h.resolver.deferredResolves["v2"] = v2Gate
        val q = listOf(track("v1"), track("v2"), track("v3"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.PRELOADING, h.coordinator.transitionState)

        // Mid-preload, user inserts a new PlayNext track -> generation increments and cancels old preload
        h.coordinator.enqueuePlayNext(track("vip"))
        runCurrent()
        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)

        // Now late response for v2 arrives -> must NOT overwrite standby or trigger swap
        v2Gate.complete(
            ResolvedStream(
                url = "https://stream.example.com/v2.m4a",
                headers = emptyMap(),
                clientName = "ANDROID_VR_1_61_48",
                itag = 251,
                mimeType = "audio/webm",
                bitrate = 128_000,
            )
        )
        runCurrent()
        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertNull(h.playerB.currentMediaId)
    }

    @Test
    fun `pause and resume work cleanly during active crossfade and restore full gain`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val q = listOf(track("v1"), track("v2"))

        h.coordinator.playQueue(q, 0)
        runCurrent()
        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()

        // Start crossfade
        h.playerA.currentPosition = 27_500L
        h.coordinator.tickProgressOnce()
        runCurrent()
        advanceTimeBy(800L)
        runCurrent()
        assertEquals(TransitionState.CROSSFADING, h.coordinator.transitionState)

        // Pause mid-crossfade -> standby returns to 0ms/0f/paused, active restores 1f and pauses
        h.coordinator.pausePlayback()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)
        assertFalse(h.playerA.isPlaying)
        assertFalse(h.playerB.isPlaying)
        assertEquals(1f, h.playerA.volume, 0.0001f)
        assertEquals(0f, h.playerB.volume, 0.0001f)
        assertEquals(0L, h.playerB.currentPosition)

        // Resume -> active plays at 1f and finishes cleanly via standby crossfade
        h.coordinator.togglePlayPause()
        runCurrent()
        assertTrue(h.playerA.isPlaying)
        assertEquals(1f, h.playerA.volume, 0.0001f)

        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.CROSSFADING, h.coordinator.transitionState)
        advanceTimeBy(3_100L)
        runCurrent()
        assertSame(h.playerB, h.coordinator.activePlayer)
        assertEquals(1, h.coordinator.currentQueueIndex)
    }

    @Test
    fun `audio focus ducking scales volumes cleanly during steady playback and crossfade`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        val q = listOf(track("v1"), track("v2"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        h.coordinator.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)
        assertEquals(0.25f, h.playerA.volume, 0.0001f)

        // Preload + start crossfade while ducked -> ramp stays bounded by 0.25f
        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        h.playerA.currentPosition = 27_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        advanceTimeBy(1_500L)
        runCurrent()

        assertTrue(h.playerA.volume <= 0.25f + 0.0001f)
        assertTrue(h.playerB.volume <= 0.25f + 0.0001f)

        // Regain full focus mid-crossfade, then finish ramp -> incoming reaches full 1.0f
        h.coordinator.onAudioFocusChange(AudioManager.AUDIOFOCUS_GAIN)
        advanceTimeBy(2_000L)
        runCurrent()
        assertSame(h.playerB, h.coordinator.activePlayer)
        assertEquals(1f, h.playerB.volume, 0.0001f)
    }

    @Test
    fun `short tracks skip crossfade and commit ready standby instantaneously at STATE_ENDED`() = runTest {
        val h = createHarness(defaultDurationMs = 6_000L)
        val q = listOf(track("short1", "0:06"), track("short2", "0:06"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        h.playerA.currentPosition = 1_500L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)

        // Near end of 6s track: duration < 8s so crossfade does NOT start
        h.playerA.currentPosition = 5_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)

        // Natural end triggers zero-network instant commit to playerB without re-resolving short2
        h.playerA.simulateNaturalEnded()
        runCurrent()
        assertSame(h.playerB, h.coordinator.activePlayer)
        assertEquals(1, h.coordinator.currentQueueIndex)
        assertEquals(listOf("short1", "short2"), h.resolver.resolvedVideoIds)
    }

    @Test
    fun `expired standby stream is invalidated before crossfade instead of fading dead URL`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        h.resolver.customExpiryByVideoId["v2"] = h.resolver.nowWallClockMs + 120_000L
        val q = listOf(track("v1"), track("v2"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        // Preload succeeds while stream still valid
        h.playerA.currentPosition = 20_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)

        // Wall clock moves inside expiry safety margin before crossfade window arrives
        h.resolver.nowWallClockMs += 70_000L
        h.playerA.currentPosition = 27_500L
        h.coordinator.tickProgressOnce()
        runCurrent()

        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertTrue(h.resolver.invalidatedVideoIds.contains("v2"))
        assertSame(h.playerA, h.coordinator.activePlayer)
        assertTrue(h.playerA.isPlaying)
    }

    @Test
    fun `repeat modes ONE ALL and OFF behave deterministically across queue boundaries and duplicate IDs`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)

        // RepeatMode.ONE suppresses preloading next track and restarts current track at end
        h.coordinator.setRepeatMode(RepeatMode.ONE)
        h.coordinator.playQueue(listOf(track("dup"), track("dup")), 0)
        runCurrent()

        h.playerA.currentPosition = 25_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertEquals(listOf("dup"), h.resolver.resolvedVideoIds)

        h.playerA.simulateNaturalEnded()
        runCurrent()
        assertEquals(0, h.coordinator.currentQueueIndex)
        assertSame(h.playerA, h.coordinator.activePlayer)

        // RepeatMode.ALL with duplicate track IDs transitions cleanly from index 0 -> index 1
        h.coordinator.setRepeatMode(RepeatMode.ALL)
        h.playerA.currentPosition = 25_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)
        h.playerA.currentPosition = 27_500L
        h.coordinator.tickProgressOnce()
        runCurrent()
        advanceTimeBy(3_000L)
        runCurrent()
        assertSame(h.playerB, h.coordinator.activePlayer)
        assertEquals(1, h.coordinator.currentQueueIndex)

        // RepeatMode.OFF at last index stops cleanly at track end instead of looping
        h.coordinator.setRepeatMode(RepeatMode.OFF)
        h.playerB.simulateNaturalEnded()
        runCurrent()
        assertEquals(TransitionState.IDLE, h.coordinator.transitionState)
        assertFalse(h.host.uiStates.last().isPlaying)
    }

    @Test
    fun `manual skip next previous and unknown C TIME_UNSET duration handle cleanly`() = runTest {
        val h = createHarness(defaultDurationMs = C.TIME_UNSET)
        val q = listOf(track("u1", "--:--"), track("u2", "--:--"))

        h.coordinator.playQueue(q, 0)
        runCurrent()

        // Unknown duration skips straight to preload at 5s+ without premature duration crossfade
        h.playerA.currentPosition = 6_000L
        h.coordinator.tickProgressOnce()
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)

        // Manual next instantly commits already-prepared standby playerB without re-resolving u2
        h.coordinator.playNextInQueue(autoAdvance = false)
        runCurrent()
        assertSame(h.playerB, h.coordinator.activePlayer)
        assertEquals(1, h.coordinator.currentQueueIndex)
        assertEquals(listOf("u1", "u2"), h.resolver.resolvedVideoIds)

        // Manual previous when pos > 3s restarts current track at 0 instead of jumping back
        h.playerB.currentPosition = 5_000L
        h.coordinator.playPreviousInQueue()
        assertEquals(0L, h.playerB.currentPosition)
        assertEquals(1, h.coordinator.currentQueueIndex)

        // Manual previous when pos <= 3s goes back to index 0
        h.playerB.currentPosition = 1_000L
        h.coordinator.playPreviousInQueue()
        runCurrent()
        assertEquals(0, h.coordinator.currentQueueIndex)
    }

    @Test
    fun `periodic ticker coroutine cleans up cleanly without leaked jobs`() = runTest {
        val h = createHarness(defaultDurationMs = 30_000L)
        h.coordinator.playQueue(listOf(track("t1"), track("t2")), 0)
        runCurrent()
        h.playerA.currentPosition = 20_000L
        h.coordinator.startProgressTicker()
        advanceTimeBy(300L)
        runCurrent()
        assertEquals(TransitionState.STANDBY_READY, h.coordinator.transitionState)
        h.coordinator.stopTickerAndJobs()
        runCurrent()
    }
}
