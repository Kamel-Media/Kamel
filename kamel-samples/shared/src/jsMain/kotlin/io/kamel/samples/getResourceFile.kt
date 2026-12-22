package io.kamel.samples

import io.kamel.core.utils.File
import kotlinx.browser.window
import kotlinx.coroutines.await

public actual suspend fun getResourceFile(fileResourcePath: String): File {
    // RequestInit() sets `cache` to null, which browsers reject
    val blob =
        window.fetch("composeResources/io.kamel.samples.generated.resources/$fileResourcePath", js("({})")).await().blob()
            .await()
    return File(
        org.w3c.files.File(
            arrayOf(blob), fileResourcePath
        )
    )
}