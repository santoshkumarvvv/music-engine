package com.mikasa.engine.viewmodels

import com.mikasa.engine.pages.HomePage

object HomeCache {
    @Volatile
    var homePage: HomePage? = null
}
