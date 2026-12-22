package io.kamel.core.fetcher

import io.kamel.core.DataSource
import io.kamel.core.Resource
import io.kamel.core.config.ResourceConfig
import io.kamel.core.utils.File
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.w3c.fetch.Response
import org.w3c.files.Blob
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.Promise
import kotlin.reflect.KClass

/**
 * Fetcher that fetches [ByteReadChannel] from a `file://` [Url].
 *
 * The path is looked up in the origin private file system, then requested from the server hosting the page.
 */
internal actual val FileUrlFetcher = object : Fetcher<Url> {
    override val inputDataKClass: KClass<Url> = Url::class

    override val source: DataSource = DataSource.Disk

    override val Url.isSupported: Boolean
        get() = protocol.name == "file"

    @OptIn(ExperimentalWasmJsInterop::class)
    override fun fetch(
        data: Url, resourceConfig: ResourceConfig
    ): Flow<Resource<ByteReadChannel>> = flow {
        val filePath = data.encodedPath
        val blob: JsAny = findPrivateFile(filePath).await<Blob?>()
            ?: window.fetch(data.encodedPath).await<Response>().blob().await<Blob>()
        val file = File(
            org.w3c.files.File(
                jsArrayOf(blob), filePath
            )
        )
        val byteReadChannel = FileFetcher.fetch(file, resourceConfig).first() as Resource.Success<ByteReadChannel>
        emit(Resource.Success(byteReadChannel.value, FileFetcher.source))
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
internal fun <T : JsAny> jsArrayOf(vararg elements: T?): JsArray<T?> {
    val array = JsArray<T?>()
    for (i in elements.indices) {
        array[i] = elements[i]
    }
    return array
}

/**
 * Finds a file in the [origin private file system](https://developer.mozilla.org/en-US/docs/Web/API/File_System_API/Origin_private_file_system).
 * Resolves to null if it doesn't exist or the file system isn't available.
 */
@OptIn(ExperimentalWasmJsInterop::class)
private fun findPrivateFile(encodedPath: String): Promise<Blob?> = js(
    """
    Promise.resolve().then(function () {
        var segments = encodedPath.split('/').filter(Boolean).map(decodeURIComponent);
        var name = segments.pop();
        return segments.reduce(function (directory, segment) {
            return directory.then(function (it) { return it.getDirectoryHandle(segment); });
        }, navigator.storage.getDirectory())
            .then(function (it) { return it.getFileHandle(name); })
            .then(function (it) { return it.getFile(); });
    }).catch(function () { return null; })
    """
)
