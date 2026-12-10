package com.metrolist.innertube

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = TextView(this)
        view.text = "music-engine\nInnerTube search, browse and stream URL code is in this APK."
        view.setPadding(48, 48, 48, 48)
        setContentView(view)
    }
}
