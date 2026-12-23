package io.kamel.image.config

import io.kamel.core.config.KamelConfigBuilder
import io.kamel.image.decoder.XmlUtilImageVectorDecoder

/**
 * Adds a decoder for XML Images that uses xmlutil to the [KamelConfigBuilder].
 *
 * It's an alternative to `imageVectorDecoder`, which uses the decoder of Compose Multiplatform resources.
 */
public fun KamelConfigBuilder.xmlUtilImageVectorDecoder(): Unit = decoder(XmlUtilImageVectorDecoder)
