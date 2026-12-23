package io.kamel.image.decoder

import androidx.compose.ui.graphics.painter.Painter
import io.kamel.core.config.ResourceConfig
import io.kamel.core.decoder.Decoder
import io.kamel.core.decoder.PeekableContent
import io.kamel.core.utils.findXmlRootElement
import io.ktor.utils.io.*
import org.jetbrains.compose.resources.decodeToSvgPainter
import kotlin.reflect.KClass

internal actual val SvgDecoder = object : Decoder<Painter> {

    override val outputKClass: KClass<Painter> = Painter::class

    override suspend fun canDecode(content: PeekableContent): Boolean = findXmlRootElement(content) == "svg"

    override suspend fun decode(channel: ByteReadChannel, resourceConfig: ResourceConfig): Painter {
        return channel.toByteArray().decodeToSvgPainter(resourceConfig.density)
    }
}