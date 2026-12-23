package io.kamel.image.config

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import io.kamel.core.AnimatedImage
import io.kamel.core.config.KamelConfig
import io.kamel.core.decoder.PeekableContent
import io.ktor.utils.io.*
import kotlinx.coroutines.test.runTest
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultDecodersTest {

    private suspend fun assertRecognizedAs(expected: KClass<*>?, content: String) {
        val recognized = KamelConfig.Default.decoders
            .filter { it.canDecode(PeekableContent(ByteReadChannel(content))) == true }
            .map { it.outputKClass }

        assertEquals<List<KClass<*>>>(listOfNotNull(expected), recognized)
    }

    @Test
    fun testSvg() = runTest { assertRecognizedAs(Painter::class, "<?xml version=\"1.0\"?><svg/>") }

    @Test
    fun testVector() = runTest { assertRecognizedAs(ImageVector::class, "<vector/>") }

    @Test
    fun testGif() = runTest { assertRecognizedAs(AnimatedImage::class, "GIF89a...") }

    @Test
    fun testOtherFormats() = runTest {
        listOf("PNG...", "<html/>", "GIF", "").forEach { assertRecognizedAs(null, it) }
    }
}
