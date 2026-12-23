package io.kamel.image.fetcher

import io.kamel.core.DataSource
import io.kamel.core.Resource
import io.kamel.core.config.ResourceConfigBuilder
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.toByteArray
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import media.kamel.kamel_fetcher_resources_cmp.generated.resources.Compose
import media.kamel.kamel_fetcher_resources_cmp.generated.resources.Res
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ComposeDrawableFetcherTest : ComposeResourcesTest() {

    @Test
    fun fetchReturnsPngBytes() = runTest {
        // Arrange: make the input and the Kamel configuration for this request.
        val drawable = ComposeDrawable(
            resource = Res.drawable.Compose,
            environment = getSystemResourceEnvironment(),
        )
        val resourceConfig = ResourceConfigBuilder(coroutineContext).build()

        val result = ComposeDrawableFetcher
            .fetch(drawable, resourceConfig)
            .first()

        val success = assertIs<Resource.Success<ByteReadChannel>>(result)
        assertEquals(DataSource.Disk, success.source)

        val bytes = success.value.toByteArray()
        assertTrue (bytes.isNotEmpty(), "Expected a non-empty PNG file")

    }
}