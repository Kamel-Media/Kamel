package io.kamel.samples

import kotlinx.browser.document
import kotlinx.coroutines.await
import kotlinx.coroutines.suspendCancellableCoroutine
import org.w3c.dom.HTMLInputElement
import org.w3c.files.File
import org.w3c.files.get
import kotlin.coroutines.resume
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.Promise

internal actual suspend fun getFileUrl(resourceFileName: String): String =
    savePrivateFile(getResourceFile(resourceFileName).file)

internal actual val chooseFile: (suspend () -> String?)? = { savePrivateFile(pickFile()) }

private suspend fun pickFile(): File = suspendCancellableCoroutine { continuation ->
    val input = document.createElement("input") as HTMLInputElement
    input.type = "file"
    input.accept = "image/*"
    input.onchange = { input.files?.get(0)?.let { continuation.resume(it) } }
    input.click()
}

/** Saves [file] to the origin private file system, where Kamel looks up `file://` urls, and returns its url. */
@OptIn(ExperimentalWasmJsInterop::class)
private suspend fun savePrivateFile(file: File): String =
    writePrivateFile(file.name.substringAfterLast("/"), file).await<JsString>().toString()

@OptIn(ExperimentalWasmJsInterop::class)
private fun writePrivateFile(name: String, file: File): Promise<JsString> = js(
    """
    navigator.storage.getDirectory()
        .then(function (it) { return it.getFileHandle(name, { create: true }); })
        .then(function (it) { return it.createWritable(); })
        .then(function (it) { return it.write(file).then(function () { return it.close(); }); })
        .then(function () { return 'file:///' + encodeURIComponent(name); })
    """
)
