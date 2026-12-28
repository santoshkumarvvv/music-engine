package com.mikasa.engine.data.remote

import kotlinx.coroutines.delay

object AppleMusicRequestThrottle {
    suspend fun awaitTurn() {
        delay(25L)
    }
}
