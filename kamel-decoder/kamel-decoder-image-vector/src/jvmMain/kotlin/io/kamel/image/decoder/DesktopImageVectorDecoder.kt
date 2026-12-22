package io.kamel.image.decoder

import androidx.compose.ui.graphics.vector.ImageVector
import io.kamel.core.config.ResourceConfig
import io.kamel.core.decoder.Decoder
import io.ktor.utils.io.*
import org.jetbrains.compose.resources.decodeToImageVector
import kotlin.reflect.KClass

internal actual val ImageVectorDecoder = object : Decoder<ImageVector> {

    override val outputKClass: KClass<ImageVector> = ImageVector::class

    override suspend fun decode(channel: ByteReadChannel, resourceConfig: ResourceConfig): ImageVector {
        return channel.toByteArray().decodeToImageVector(resourceConfig.density)
    }
}