package com.mikasa.music.utils

class PlatformLock constructor() {
    private val guard = Any()

    fun <T> withLock(block: () -> T): T = synchronized(guard, block)
}
