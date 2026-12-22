package io.kamel.samples

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import java.awt.FileDialog
import java.awt.Frame

internal actual suspend fun getFileUrl(resourceFileName: String): String =
    "file://" + FileSystem.SYSTEM.canonicalize("./src/commonMain/composeResources/$resourceFileName".toPath())

// Off the UI thread, since the dialog blocks and would make Compose run this coroutine twice
internal actual val chooseFile: (suspend () -> String?)? = {
    withContext(Dispatchers.IO) {
        val dialog = FileDialog(null as Frame?, "Choose image")
        dialog.isVisible = true
        dialog.files.firstOrNull()?.let { "file://" + it.toURI().rawPath }
    }
}
