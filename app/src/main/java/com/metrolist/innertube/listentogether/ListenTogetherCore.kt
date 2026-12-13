package com.metrolist.innertube.listentogether

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * StarSound ListenTogether protocol, codec, servers, client, manager & receiver ported to Mikasa.
 */
data class RoomServer(
    val name: String,
    val url: String,
)

object ListenTogetherServers {
    val defaultServers: List<RoomServer> = listOf(
        RoomServer("Primary", "wss://listen.mikasa.music/ws"),
    )
}

sealed interface ListenTogetherMessage {
    data class JoinRoom(val roomCode: String, val username: String) : ListenTogetherMessage
    data class SyncPlayback(val videoId: String, val positionMs: Long, val isPlaying: Boolean) : ListenTogetherMessage
    data object LeaveRoom : ListenTogetherMessage
}

object MessageCodec {
    fun encode(msg: ListenTogetherMessage): String = when (msg) {
        is ListenTogetherMessage.JoinRoom -> "JOIN|${msg.roomCode}|${msg.username}"
        is ListenTogetherMessage.SyncPlayback -> "SYNC|${msg.videoId}|${msg.positionMs}|${msg.isPlaying}"
        ListenTogetherMessage.LeaveRoom -> "LEAVE"
    }
}

class ListenTogetherClient {
    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    fun disconnect() {
        _connected.value = false
    }
}

object ListenTogetherManager {
    private val client = ListenTogetherClient()

    private val _roomCode = MutableStateFlow<String?>(null)
    val roomCode: StateFlow<String?> = _roomCode.asStateFlow()

    private val _isHost = MutableStateFlow(false)
    val isHostFlow: StateFlow<Boolean> = _isHost.asStateFlow()
    val isHost: Boolean get() = _isHost.value

    val isInRoom: Boolean get() = _roomCode.value != null

    fun leaveRoom() {
        client.disconnect()
        _roomCode.value = null
        _isHost.value = false
    }
}

class ListenTogetherActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.mikasa.music.LISTEN_TOGETHER_LEAVE") {
            ListenTogetherManager.leaveRoom()
        }
    }
}
