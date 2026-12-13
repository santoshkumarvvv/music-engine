package com.metrolist.innertube.wrapped

data class MessagePair(
    val range: LongRange,
    val tease: String,
    val reveal: String,
)

object WrappedRepository {
    val minutesMessages: List<MessagePair> = listOf(
        MessagePair(0L..60L, "Just warming up…", "Every great playlist starts with a single track."),
        MessagePair(61L..600L, "Finding your rhythm…", "Steady rotation across your favorite artists."),
        MessagePair(601L..Long.MAX_VALUE, "Non-stop rotation…", "Music was the soundtrack to your year."),
    )

    fun messageForMinutes(minutes: Long): MessagePair =
        minutesMessages.firstOrNull { minutes in it.range } ?: minutesMessages.last()
}
