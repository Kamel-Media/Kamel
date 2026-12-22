package io.kamel.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import io.kamel.core.config.KamelConfig
import io.kamel.core.config.KamelConfigBuilder
import io.kamel.core.config.ResourceConfig
import io.kamel.core.config.ResourceConfigBuilder
import io.kamel.core.decoder.Decoder
import io.kamel.core.fetcher.Fetcher
import io.ktor.utils.io.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.test.runTest
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class LoadImageResourceTest {

    private val bitmap = object : ImageBitmap {
        override val width = 1
        override val height = 1
        override val colorSpace = ColorSpaces.Srgb
        override val hasAlpha = true
        override val config = ImageBitmapConfig.Argb8888
        override fun prepareToDraw() {}
        override fun readPixels(
            buffer: IntArray, startX: Int, startY: Int, width: Int, height: Int, bufferOffset: Int, stride: Int
        ) {}
    }
    private val svg: Painter = ColorPainter(Color.Red)
    private val vector = ImageVector.Builder("vector", 1.dp, 1.dp, 1f, 1f).build()
    private val gif = object : AnimatedImage {
        @Composable
        override fun animate(): ImageBitmap = bitmap
    }

    private val decoded = mutableListOf<String>()

    private fun <T : Any> KamelConfigBuilder.fakeDecoder(type: KClass<T>, value: T) = decoder(object : Decoder<T> {
        override val outputKClass = type
        override suspend fun decode(channel: ByteReadChannel, resourceConfig: ResourceConfig): T {
            decoded += channel.toByteArray().decodeToString()
            return value
        }
    })

    private fun config(content: ByteArray, withGif: Boolean = true) = KamelConfig {
        imageBitmapCacheSize = 1
        svgCacheSize = 1
        imageVectorCacheSize = 1
        animatedImageCacheSize = 1
        fetcher(object : Fetcher<String> {
            override val inputDataKClass = String::class
            override val source = DataSource.Network
            override val String.isSupported get() = true
            override fun fetch(data: String, resourceConfig: ResourceConfig): Flow<Resource<ByteReadChannel>> =
                flowOf(Resource.Success(ByteReadChannel(content), source))
        })
        fakeDecoder(ImageBitmap::class, bitmap)
        fakeDecoder(Painter::class, svg)
        fakeDecoder(ImageVector::class, vector)
        if (withGif) fakeDecoder(AnimatedImage::class, gif)
    }

    private fun assertLoads(expected: Any, content: String, withGif: Boolean = true) = runTest {
        val config = config(content.encodeToByteArray(), withGif)
        val resourceConfig = ResourceConfigBuilder(coroutineContext).build()
        assertNull(config.loadCachedImageResourceOrNull("image"))

        val result = config.loadImageResource("image", resourceConfig).last()

        assertEquals(expected, assertIs<Resource.Success<Any>>(result).value)
        assertEquals(listOf(content), decoded, "The decoder should get the whole file")
        assertEquals(Resource.Success(expected, DataSource.Memory), config.loadCachedImageResourceOrNull("image"))
    }

    @Test
    fun testGif() = assertLoads(gif, "GIF89a...")

    @Test
    fun testGifWithoutAnimatedImageDecoder() = assertLoads(bitmap, "GIF89a...", withGif = false)

    @Test
    fun testSvg() = assertLoads(svg, "<svg xmlns=\"http://www.w3.org/2000/svg\"/>")

    @Test
    fun testSvgWithProlog() = assertLoads(
        svg,
        "\uFEFF<?xml version=\"1.0\"?>\n<!-- <vector> -->\n<!DOCTYPE svg PUBLIC \"-//W3C//DTD SVG 1.1//EN\" \"svg11.dtd\">\n<svg/>"
    )

    @Test
    fun testSvgAfterBlankLines() = assertLoads(svg, "\n\n\n\n\n<svg/>")

    @Test
    fun testSvgWithNamespacePrefix() = assertLoads(svg, "<ns0:svg xmlns:ns0=\"http://www.w3.org/2000/svg\"/>")

    @Test
    fun testVector() = assertLoads(vector, "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"/>")

    @Test
    fun testOtherXml() = assertLoads(bitmap, "<html><svg/></html>")

    @Test
    fun testBitmap() = assertLoads(bitmap, "\u0089PNG...")

    @Test
    fun testShortFile() = assertLoads(bitmap, "abc")
}
