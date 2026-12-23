@file:Suppress("UNCHECKED_CAST")

package io.kamel.core.utils

import io.kamel.core.config.KamelConfig
import io.kamel.core.decoder.Decoder
import io.kamel.core.decoder.PeekableContent
import io.kamel.core.fetcher.Fetcher
import kotlin.reflect.KClass

internal fun KamelConfig.mapInput(input: Any, inputKClass: KClass<*>): Any {

    val output = mappers[inputKClass]
        ?.lastOrNull { mapper -> with(mapper) { input.isSupported } }
        ?.map(input)

    return output ?: input
}

internal fun <T : Any> KamelConfig.findFetcherFor(data: T): Fetcher<T> {

    val type = data::class

    val fetcher = fetchers.findLast { fetcher ->

        val fetcherType = fetcher.inputDataKClass

        val isSameType = fetcherType == type

        isSameType && with(fetcher) { data.isSupported }
    }

    checkNotNull(fetcher) { "Unable to find a fetcher for $type" }

    return fetcher as Fetcher<T>
}

internal suspend fun <T : Any> KamelConfig.findDecoderFor(type: KClass<T>, content: PeekableContent): Decoder<T> {

    val decodersOfType = decoders.filter { decoder -> decoder.outputKClass == type }

    // The caller may know the type better than the decoders do, so use one even if they all reject the content
    val decoder = decodersOfType.findLast { decoder -> decoder.canDecode(content) != false }
        ?: decodersOfType.lastOrNull()

    checkNotNull(decoder) { "Unable to find a decoder for $type" }

    return decoder as Decoder<T>
}
