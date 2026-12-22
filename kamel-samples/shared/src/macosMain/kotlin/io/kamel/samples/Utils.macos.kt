package io.kamel.samples

import platform.AppKit.NSModalResponseOK
import platform.AppKit.NSOpenPanel
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

// Not runModal, which blocks and makes Compose run this coroutine twice
internal actual val chooseFile: (suspend () -> String?)? = {
    val panel = NSOpenPanel.openPanel()
    suspendCoroutine { continuation ->
        panel.beginWithCompletionHandler { response ->
            continuation.resume(if (response == NSModalResponseOK) panel.URL?.absoluteString else null)
        }
    }
}
