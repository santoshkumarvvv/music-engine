package com.metrolist.innertube.utils

import android.content.Context
import com.metrolist.innertube.pages.HomePage

data class HomeFeedSnapshot(val page: HomePage?)

object HomeFeedSnapshotStore {
    fun load(@Suppress("UNUSED_PARAMETER") context: Context): HomeFeedSnapshot? = null
}
