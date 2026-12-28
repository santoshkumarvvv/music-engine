package com.mikasa.engine.utils

import android.content.Context
import com.mikasa.engine.pages.HomePage

data class HomeFeedSnapshot(val page: HomePage?)

object HomeFeedSnapshotStore {
    fun load(@Suppress("UNUSED_PARAMETER") context: Context): HomeFeedSnapshot? = null
}
