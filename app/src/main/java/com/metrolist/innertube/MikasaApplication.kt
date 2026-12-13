package com.metrolist.innertube

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt Application entry-point enabling real @HiltViewModel & @Singleton Room Database injection.
 */
@HiltAndroidApp
class MikasaApplication : Application()
