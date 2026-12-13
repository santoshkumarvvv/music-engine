package com.metrolist.innertube.viewmodels

import com.metrolist.innertube.pages.HomePage

object HomeCache {
    @Volatile
    var homePage: HomePage? = null
}
