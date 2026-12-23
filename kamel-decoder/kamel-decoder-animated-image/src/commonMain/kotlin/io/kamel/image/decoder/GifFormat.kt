package io.kamel.image.decoder

import io.kamel.core.decoder.PeekableContent

internal suspend fun isGif(content: PeekableContent): Boolean = content.peek(4).decodeToString() == "GIF8"
