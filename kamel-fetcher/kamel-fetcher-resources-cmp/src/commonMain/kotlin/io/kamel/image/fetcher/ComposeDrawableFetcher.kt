package io.kamel.image.fetcher

import androidx.compose.runtime.Composable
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
import org.jetbrains.compose.resources.rememberResourceEnvironment

/**
 * A Compose Multiplatform drawable that Kamel can load.
 * @see composeDrawable
 */
public data class ComposeDrawable(
    val resource: DrawableResource,
    val environment: ResourceEnvironment,
)

/**
 * Creates a [ComposeDrawable] for the current theme, language and screen density.
 */
@Composable
public fun composeDrawable(resource: DrawableResource): ComposeDrawable =
    ComposeDrawable(resource, rememberResourceEnvironment())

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