package io.kamel.core.decoder

import io.ktor.utils.io.*

/**
 * Gives access to the start of an image without consuming it, so that a [Decoder] can check its format.
 */
public class PeekableContent(private val channel: ByteReadChannel) {

    /**
     * Returns the first [size] bytes, or fewer if the image is shorter. Calling it again starts from the beginning.
     * @param size at most 64 KB.
     */
    public suspend fun peek(size: Int = DefaultPeekSize): ByteArray {
        require(size in 0..MaxPeekSize) { "Can't peek $size bytes, the maximum is $MaxPeekSize" }

        // Ktor's peek returns null if there are fewer bytes than requested
        val available = if (channel.awaitContent(size)) size else minOf(size, channel.availableForRead)
        return channel.peek(available)?.toByteArray() ?: ByteArray(0)
    }

    internal companion object {
        const val DefaultPeekSize: Int = 1024

        /** Has to be less than what a [ByteReadChannel] can buffer, otherwise peeking would never finish. */
        const val MaxPeekSize: Int = 64 * 1024
    }
}
