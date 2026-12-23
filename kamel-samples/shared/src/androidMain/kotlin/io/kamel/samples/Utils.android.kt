package io.kamel.samples

import okio.FileSystem
import okio.Path.Companion.toPath

internal actual suspend fun getFileUrl(resourceFileName: String): String =
    "file://" + FileSystem.SYSTEM.canonicalize("./src/commonMain/composeResources/$resourceFileName".toPath())

internal actual val chooseFile: (suspend () -> String?)? = null
