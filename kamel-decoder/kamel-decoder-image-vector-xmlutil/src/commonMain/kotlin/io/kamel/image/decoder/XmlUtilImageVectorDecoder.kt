package io.kamel.image.decoder

import androidx.compose.ui.graphics.vector.ImageVector
import io.kamel.core.config.ResourceConfig
import io.kamel.core.decoder.Decoder
import io.kamel.core.decoder.PeekableContent
import io.kamel.core.utils.findXmlRootElement
import io.ktor.utils.io.*
import loadXmlImageVector
import kotlin.reflect.KClass

/**
 * Decodes and transfers [ByteReadChannel] to [ImageVector] using [xmlutil](https://github.com/pdvrieze/xmlutil).
 */
internal object XmlUtilImageVectorDecoder : Decoder<ImageVector> {

    override val outputKClass: KClass<ImageVector> = ImageVector::class

    override suspend fun canDecode(content: PeekableContent): Boolean = findXmlRootElement(content) == "vector"

    override suspend fun decode(channel: ByteReadChannel, resourceConfig: ResourceConfig): ImageVector {
        val xml = channel.toByteArray().decodeToString()
        return loadXmlImageVector(xml, resourceConfig.density)
    }
}