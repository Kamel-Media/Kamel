package io.kamel.core

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import io.kamel.core.cache.Cache
import io.kamel.core.config.KamelConfig
import io.kamel.core.config.ResourceConfig
import io.kamel.core.decoder.Decoder
import io.kamel.core.fetcher.Fetcher
import io.kamel.core.mapper.Mapper
import io.kamel.core.utils.findDecoderFor
import io.kamel.core.utils.findFetcherFor
import io.kamel.core.utils.mapInput
import io.ktor.utils.io.*
import kotlinx.coroutines.flow.*
import kotlin.reflect.KClass

/**
 * Loads an [ImageBitmap]. This includes mapping, fetching, decoding and caching the image resource.
 * @see Fetcher
 * @see Decoder
 * @see Mapper
 * @see Cache
 */
public fun <I : Any> KamelConfig.loadImageBitmapResource(
    data: I,
    resourceConfig: ResourceConfig,
    dataKClass: KClass<*> = data::class,
): Flow<Resource<ImageBitmap>> = loadResource(data, dataKClass, resourceConfig, imageBitmapCache)

/**
 * Loads an [ImageVector]. This includes mapping, fetching, decoding and caching the image resource.
 * @see Fetcher
 * @see Decoder
 * @see Mapper
 * @see Cache
 */
public fun KamelConfig.loadImageVectorResource(
    data: Any,
    resourceConfig: ResourceConfig,
    dataKClass: KClass<*> = data::class
): Flow<Resource<ImageVector>> = loadResource(data, dataKClass, resourceConfig, imageVectorCache)

/**
 * Loads SVG [Painter]. This includes mapping, fetching, decoding and caching the image resource.
 * @see Fetcher
 * @see Decoder
 * @see Mapper
 * @see Cache
 */
public fun KamelConfig.loadSvgResource(
    data: Any,
    resourceConfig: ResourceConfig,
    dataKClass: KClass<*> = data::class
): Flow<Resource<Painter>> = loadResource(data, dataKClass, resourceConfig, svgCache)

/**
 * Loads a gif [AnimatedImage]. This includes mapping, fetching, decoding and caching the image resource.
 * @see Fetcher
 * @see Decoder
 * @see Mapper
 * @see Cache
 */
public fun KamelConfig.loadAnimatedImageResource(
    data: Any,
    resourceConfig: ResourceConfig,
    dataKClass: KClass<*> = data::class
): Flow<Resource<AnimatedImage>> = loadResource(data, dataKClass, resourceConfig, animatedImageCache)

/**
 * Loads an image of any supported format, choosing the decoder from the content of the image.
 * @see Fetcher
 * @see Decoder
 * @see Mapper
 * @see Cache
 */
public fun KamelConfig.loadImageResource(
    data: Any,
    resourceConfig: ResourceConfig,
    dataKClass: KClass<*> = data::class
): Flow<Resource<Any>> = flow {
    val cachedResource = loadCachedImageResourceOrNull(data, dataKClass)
    if (cachedResource != null) {
        emit(cachedResource)
    } else {
        val output = mapInput(data, dataKClass)
        val dataFlow = findFetcherFor(output).fetch(output, resourceConfig).map { resource ->
            resource.map { channel -> decodeImage(channel, output, resourceConfig) }
        }
        emitAll(dataFlow)
    }
}.catch { emit(Resource.Failure(it)) }

private suspend fun KamelConfig.decodeImage(channel: ByteReadChannel, key: Any, resourceConfig: ResourceConfig): Any {
    val start = channel.peek(4)?.toByteArray()?.decodeToString().orEmpty()
    if (start == "GIF8" && decoders.any { it.outputKClass == AnimatedImage::class }) {
        return decode(channel, key, resourceConfig, animatedImageCache)
    }

    val textStart = start.trimStart('\uFEFF', ' ', '\t', '\r', '\n')
    if (textStart.isNotEmpty() && !textStart.startsWith('<')) {
        return decode(channel, key, resourceConfig, imageBitmapCache)
    }

    val bytes = channel.toByteArray()
    return when (findRootElement(bytes.decodeToString())) {
        "svg" -> decode(ByteReadChannel(bytes), key, resourceConfig, svgCache)
        "vector" -> decode(ByteReadChannel(bytes), key, resourceConfig, imageVectorCache)
        else -> decode(ByteReadChannel(bytes), key, resourceConfig, imageBitmapCache)
    }
}

private suspend inline fun <reified T : Any> KamelConfig.decode(
    channel: ByteReadChannel,
    key: Any,
    resourceConfig: ResourceConfig,
    cache: Cache<Any, T>,
): T = findDecoderFor<T>().decode(channel, resourceConfig).also { cache[key] = it }

// Skips comments, since they can contain tags too, and namespace prefixes, as in <ns0:svg>
private val commentOrElement = Regex("<!--[\\s\\S]*?-->|<(?:[\\w.-]+:)?([A-Za-z]\\w*)")

private fun findRootElement(xml: String): String? =
    commentOrElement.findAll(xml).map { it.groupValues[1] }.firstOrNull { it.isNotEmpty() }

private inline fun <reified T : Any> KamelConfig.loadResource(
    data: Any,
    dataKClass: KClass<*>,
    resourceConfig: ResourceConfig,
    cache: Cache<Any, T>,
): Flow<Resource<T>> = flow {
    val output = mapInput(data, dataKClass)
    val cachedData = cache[output]
    if (cachedData != null) {
        val resource = Resource.Success(cachedData, DataSource.Memory)
        emit(resource)
    } else {
        val fetcher = findFetcherFor(output)
        val decoder = findDecoderFor<T>()
        val bytesFlow = fetcher.fetch(output, resourceConfig)
        val dataFlow = bytesFlow.map { resource ->
            resource.map { channel ->
                decoder.decode(channel, resourceConfig).also {
                    cache[output] = it
                }
            }
        }
        emitAll(dataFlow)
    }
}.catch { emit(Resource.Failure(it)) }

/**
 * Loads a cached [ImageBitmap], [ImageVector], or SVG [Painter] from memory. This includes mapping and loading the
 * cached image resource. If no resource has been cached for the provided data, `null` is returned.
 * @see Mapper
 * @see Cache
 */
public fun <T : Any> KamelConfig.loadCachedResourceOrNull(
    data: Any,
    cache: Cache<Any, T>,
    dataKClass: KClass<*> = data::class,
): Resource<T>? {
    val output = mapInput(data, dataKClass)
    return cache[output]?.let { Resource.Success(it, DataSource.Memory) }
}

/**
 * Loads a cached image of any supported format from memory. If no resource has been cached for the provided data,
 * `null` is returned.
 * @see Mapper
 * @see Cache
 */
public fun KamelConfig.loadCachedImageResourceOrNull(
    data: Any,
    dataKClass: KClass<*> = data::class,
): Resource<Any>? {
    val output = mapInput(data, dataKClass)
    val cached = imageBitmapCache[output] ?: svgCache[output] ?: imageVectorCache[output] ?: animatedImageCache[output]
    return cached?.let { Resource.Success(it, DataSource.Memory) }
}
