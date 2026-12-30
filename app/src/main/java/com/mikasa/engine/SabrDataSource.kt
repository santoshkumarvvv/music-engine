package com.mikasa.engine

import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.TransferListener
import com.metrolist.innertubex.sabr.ExperimentalSabrApi
import com.metrolist.innertubex.sabr.SabrAudioStream
import com.metrolist.innertubex.sabr.SabrBootstrap
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * In-memory registry of active resolved streams (SABR bootstraps + per-stream HTTP headers).
 */
object StreamSessionRegistry {
    private const val MAX_REGISTRY_ENTRIES = 64
    private val registryLock = Any()
    private val streamsByVideoId = object : LinkedHashMap<String, ResolvedStream>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ResolvedStream>?): Boolean =
            size > MAX_REGISTRY_ENTRIES
    }
    private val headersByUrl = object : LinkedHashMap<String, Map<String, String>>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Map<String, String>>?): Boolean =
            size > MAX_REGISTRY_ENTRIES
    }

    fun register(videoId: String, stream: ResolvedStream) {
        synchronized(registryLock) {
            streamsByVideoId[videoId] = stream
            if (stream.url.startsWith("http", ignoreCase = true) && stream.headers.isNotEmpty()) {
                headersByUrl[stream.url] = stream.headers
            }
        }
    }

    fun invalidate(videoId: String) {
        synchronized(registryLock) {
            val removed = streamsByVideoId.remove(videoId)
            if (removed != null) {
                headersByUrl.remove(removed.url)
            }
        }
    }

    fun getSabrBootstrap(videoId: String): SabrBootstrap? =
        synchronized(registryLock) { streamsByVideoId[videoId]?.sabrBootstrap }

    fun getHeadersForUrl(url: String): Map<String, String>? =
        synchronized(registryLock) { headersByUrl[url] }
}

/**
 * Media3 DataSource that streams real YouTube SABR audio via InnerTubeX's SabrAudioStream.
 */
@OptIn(UnstableApi::class, ExperimentalSabrApi::class)
class SabrDataSource : BaseDataSource(/* isNetwork = */ true) {

    companion object {
        private const val TAG = "SabrDataSource"
        private const val CHANNEL_CAPACITY = 64
        private const val MAX_STREAM_RETRIES = 3
        private const val RETRY_BASE_DELAY_MS = 500L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var currentUri: Uri? = null
    private var producerJob: Job? = null
    private var chunkChannel: Channel<ByteArray>? = null
    private var currentChunk: ByteArray? = null
    private var currentOffset: Int = 0
    private var bytesToSkip: Long = 0L
    @Volatile
    private var opened: Boolean = false
    @Volatile
    private var streamError: Throwable? = null

    override fun open(dataSpec: DataSpec): Long {
        val uri = dataSpec.uri
        val videoId = uri.host?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.takeIf { it.isNotBlank() }
            ?: throw IOException("Invalid SABR URI: $uri")

        val initialBootstrap = StreamSessionRegistry.getSabrBootstrap(videoId)
            ?: throw IOException("No SABR bootstrap registered for videoId=$videoId")

        transferInitializing(dataSpec)
        currentUri = uri
        bytesToSkip = dataSpec.position.coerceAtLeast(0L)
        currentChunk = null
        currentOffset = 0
        streamError = null

        val channel = Channel<ByteArray>(capacity = CHANNEL_CAPACITY)
        chunkChannel = channel

        producerJob = scope.launch {
            var activeBootstrap = initialBootstrap
            var totalSentBytes = 0L
            var attempt = 0
            var completed = false
            try {
                while (!completed) {
                    var skipBeforeSend = totalSentBytes
                    try {
                        val sabrStream = SabrAudioStream(
                            httpClient = InnerTubeEngine.client.httpClient,
                            bootstrap = activeBootstrap,
                        )
                        sabrStream.bytes().collect { bytes ->
                            if (bytes.isEmpty()) return@collect
                            if (skipBeforeSend > 0L) {
                                if (bytes.size.toLong() <= skipBeforeSend) {
                                    skipBeforeSend -= bytes.size.toLong()
                                    return@collect
                                } else {
                                    val start = skipBeforeSend.toInt()
                                    skipBeforeSend = 0L
                                    val slice = bytes.copyOfRange(start, bytes.size)
                                    channel.send(slice)
                                    totalSentBytes += slice.size.toLong()
                                }
                            } else {
                                channel.send(bytes)
                                totalSentBytes += bytes.size.toLong()
                            }
                        }
                        completed = true
                        channel.close()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Throwable) {
                        attempt += 1
                        if (attempt > MAX_STREAM_RETRIES) {
                            throw e
                        }
                        Log.w(
                            TAG,
                            "SABR stream interrupted for $videoId at byte $totalSentBytes (attempt $attempt/$MAX_STREAM_RETRIES): ${e.message}",
                        )
                        delay(RETRY_BASE_DELAY_MS * attempt)
                        if (attempt >= 2) {
                            val refreshed = runCatching {
                                InnerTubeEngine.invalidateCachedStream(videoId)
                                InnerTubeEngine.player(videoId)
                            }.getOrNull()
                            val refreshedBootstrap = refreshed?.sabrBootstrap
                            if (refreshedBootstrap != null && refreshed.contentLengthBytes == activeBootstrap.contentLengthBytes) {
                                StreamSessionRegistry.register(videoId, refreshed)
                                activeBootstrap = refreshedBootstrap
                            } else if (refreshedBootstrap != null && totalSentBytes == 0L) {
                                StreamSessionRegistry.register(videoId, refreshed)
                                activeBootstrap = refreshedBootstrap
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                channel.close()
            } catch (e: Throwable) {
                Log.e("ERROR", "SabrDataSource stream failed for $videoId: ${e.message}", e)
                streamError = e
                channel.close(e)
            }
        }

        opened = true
        transferStarted(dataSpec)

        val totalLength = initialBootstrap.contentLengthBytes
        return if (totalLength != null && totalLength > dataSpec.position) {
            totalLength - dataSpec.position
        } else {
            C.LENGTH_UNSET.toLong()
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        val channel = chunkChannel ?: return C.RESULT_END_OF_INPUT

        while (true) {
            val chunk = currentChunk
            if (chunk != null && currentOffset < chunk.size) {
                val available = chunk.size - currentOffset
                if (bytesToSkip > 0L) {
                    val skipNow = minOf(available.toLong(), bytesToSkip).toInt()
                    currentOffset += skipNow
                    bytesToSkip -= skipNow.toLong()
                    if (currentOffset >= chunk.size) {
                        currentChunk = null
                        currentOffset = 0
                    }
                    continue
                }
                val toCopy = minOf(length, available)
                System.arraycopy(chunk, currentOffset, buffer, offset, toCopy)
                currentOffset += toCopy
                if (currentOffset >= chunk.size) {
                    currentChunk = null
                    currentOffset = 0
                }
                bytesTransferred(toCopy)
                return toCopy
            }

            val nextResult = runBlocking { channel.receiveCatching() }
            if (nextResult.isSuccess) {
                currentChunk = nextResult.getOrNull()
                currentOffset = 0
                continue
            }

            val failure = nextResult.exceptionOrNull() ?: streamError
            if (failure != null && failure !is CancellationException) {
                throw IOException("SABR audio read failed: ${failure.message}", failure)
            }
            return C.RESULT_END_OF_INPUT
        }
    }

    override fun getUri(): Uri? = currentUri

    override fun close() {
        producerJob?.cancel()
        producerJob = null
        chunkChannel?.close()
        chunkChannel = null
        currentChunk = null
        currentOffset = 0
        bytesToSkip = 0L
        streamError = null
        currentUri = null
        if (opened) {
            opened = false
            transferEnded()
        }
    }
}

/**
 * Composite Media3 DataSource that routes sabr:// URIs to SabrDataSource and http(s):// URIs
 * to DefaultHttpDataSource configured once with YouTube Music playback headers.
 */
@OptIn(UnstableApi::class)
class MikasaDataSourceFactory : DataSource.Factory {

    private val defaultHttpFactory = DefaultHttpDataSource.Factory()
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(20_000)
        .setReadTimeoutMs(30_000)
        .setDefaultRequestProperties(
            mapOf(
                "Referer" to "https://music.youtube.com",
                "Origin" to "https://music.youtube.com",
                "User-Agent" to InnerTubeEngine.CHROME_131_USER_AGENT,
            )
        )

    override fun createDataSource(): DataSource = RoutingDataSource(defaultHttpFactory)

    private class RoutingDataSource(
        private val httpFactory: DefaultHttpDataSource.Factory,
    ) : DataSource {
        private val transferListeners = mutableListOf<TransferListener>()
        private var activeDelegate: DataSource? = null

        override fun addTransferListener(transferListener: TransferListener) {
            transferListeners.add(transferListener)
            activeDelegate?.addTransferListener(transferListener)
        }

        override fun open(dataSpec: DataSpec): Long {
            val isSabr = dataSpec.uri.scheme.equals("sabr", ignoreCase = true)
            val delegate: DataSource = if (isSabr) {
                SabrDataSource()
            } else {
                val httpSource = httpFactory.createDataSource()
                val customHeaders = StreamSessionRegistry.getHeadersForUrl(dataSpec.uri.toString())
                if (!customHeaders.isNullOrEmpty()) {
                    customHeaders.forEach { (k, v) ->
                        httpSource.setRequestProperty(k, v)
                    }
                }
                httpSource
            }
            transferListeners.forEach { delegate.addTransferListener(it) }
            activeDelegate = delegate
            return delegate.open(dataSpec)
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
            activeDelegate?.read(buffer, offset, length) ?: C.RESULT_END_OF_INPUT

        override fun getUri(): Uri? = activeDelegate?.uri

        override fun getResponseHeaders(): Map<String, List<String>> =
            activeDelegate?.responseHeaders ?: emptyMap()

        override fun close() {
            try {
                activeDelegate?.close()
            } finally {
                activeDelegate = null
            }
        }
    }
}
