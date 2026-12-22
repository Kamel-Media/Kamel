package io.kamel.image.fetcher

import io.kamel.core.DataSource
import io.kamel.core.Resource
import io.kamel.core.config.KamelConfigBuilder
import io.kamel.core.config.ResourceConfig
import io.kamel.core.fetcher.Fetcher
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ResourceEnvironment
import org.jetbrains.compose.resources.getDrawableResourceBytes

/**
 * A Compose Multiplatform drawable that Kamel can load.
 * @param extension The file extension, needed for "gif", "svg" and "xml" files.
 */
public data class ComposeDrawable(
    val resource: DrawableResource,
    val environment: ResourceEnvironment,
    val extension: String = "",
) {
    // Kamel chooses the decoder from the end of this string. Compose doesn't expose the file name.
    override fun toString(): String = "ComposeDrawable.$extension"
}

/**
 * Resource fetcher for compose resource drawables.
 */
internal object ComposeDrawableFetcher : Fetcher<ComposeDrawable> {
    override val inputDataKClass = ComposeDrawable::class
    override val source = DataSource.Disk

    override val ComposeDrawable.isSupported: Boolean
        get() = true

    override fun fetch(
        data: ComposeDrawable,
        resourceConfig: ResourceConfig,
    ): Flow<Resource<ByteReadChannel>> = flow {
        val bytes = getDrawableResourceBytes(data.environment, data.resource)
        emit(Resource.Success(ByteReadChannel(bytes), source))
    }
}

public fun KamelConfigBuilder.composeDrawableFetcher() {
    fetcher(ComposeDrawableFetcher)
}