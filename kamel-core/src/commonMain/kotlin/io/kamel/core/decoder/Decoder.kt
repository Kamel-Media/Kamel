package io.kamel.core.decoder

import io.kamel.core.config.ResourceConfig
import io.ktor.utils.io.*
import kotlin.reflect.KClass

/**
 * Decodes [ByteReadChannel] to [T].
 */
public interface Decoder<T : Any> {

    /**
     * The KClass of the output of this decoder
     */
    public val outputKClass: KClass<T>

    /**
     * Whether [content] is in a format of this decoder: `true` if it is, `false` if it isn't, or `null` if this decoder
     * doesn't check the format, which is the default.
     *
     * The type of an image is the [outputKClass] of the last registered decoder that returns `true`, or a bitmap if
     * there is none. The last registered decoder of that type that doesn't return `false` then decodes the image, so
     * register format-specific decoders after general ones.
     */
    public suspend fun canDecode(content: PeekableContent): Boolean? = null

    /**
     * Decodes [channel] to [T].
     */
    public suspend fun decode(channel: ByteReadChannel, resourceConfig: ResourceConfig): T
}
