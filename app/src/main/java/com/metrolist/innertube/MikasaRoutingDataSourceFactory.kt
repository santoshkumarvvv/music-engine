package com.metrolist.innertube

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener

@OptIn(UnstableApi::class)
class MikasaRoutingDataSourceFactory(
    private val fallbackFactory: DataSource.Factory,
    private val mikasaFactory: DataSource.Factory = MikasaDataSourceFactory(),
) : DataSource.Factory {
    override fun createDataSource(): DataSource = DelegatingDataSource(fallbackFactory, mikasaFactory)

    private class DelegatingDataSource(
        private val fallbackFactory: DataSource.Factory,
        private val mikasaFactory: DataSource.Factory,
    ) : DataSource {
        private val listeners = mutableListOf<TransferListener>()
        private var active: DataSource? = null

        override fun addTransferListener(transferListener: TransferListener) {
            listeners.add(transferListener)
            active?.addTransferListener(transferListener)
        }

        override fun open(dataSpec: DataSpec): Long {
            val uriStr = dataSpec.uri.toString()
            val useMikasa =
                dataSpec.uri.scheme.equals("sabr", ignoreCase = true) ||
                    StreamSessionRegistry.getHeadersForUrl(uriStr) != null
            val delegate = if (useMikasa) mikasaFactory.createDataSource() else fallbackFactory.createDataSource()
            listeners.forEach { delegate.addTransferListener(it) }
            active = delegate
            return delegate.open(dataSpec)
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
            active?.read(buffer, offset, length) ?: C.RESULT_END_OF_INPUT

        override fun getUri(): Uri? = active?.uri

        override fun getResponseHeaders(): Map<String, List<String>> =
            active?.responseHeaders ?: emptyMap()

        override fun close() {
            try {
                active?.close()
            } finally {
                active = null
            }
        }
    }
}
