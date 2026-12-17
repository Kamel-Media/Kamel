package io.kamel.samples

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalDensity
import io.kamel.core.Resource
import io.kamel.core.config.KamelConfig
import io.kamel.core.config.ResourceConfigBuilder
import io.kamel.core.config.takeFrom
import io.kamel.core.loadAnimatedImageResource
import io.kamel.image.config.Default
import io.kamel.image.config.composeResourcesFetcher
import io.kamel.image.fetcher.ComposeDrawable
import media.kamel.kamel_samples.generated.resources.Res
import media.kamel.kamel_samples.generated.resources.parrot
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.rememberResourceEnvironment

/**
 * Sample Compose resource drawable.
 */
@Composable
public fun ComposeResourceSample(resourceImage: DrawableResource,description: String) {
    val environment = rememberResourceEnvironment()
    val drawable = remember(environment) { ComposeDrawable(resourceImage, environment) }
    val config = remember { KamelConfig { takeFrom(KamelConfig.Default); composeResourcesFetcher() } }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val resourceConfig = remember(scope, density) {
        ResourceConfigBuilder(scope.coroutineContext).apply { this.density = density }.build()
    }

    val image by remember(config, drawable, resourceConfig) {
        config.loadAnimatedImageResource(drawable, resourceConfig)
    }.collectAsState(Resource.Loading(0f), resourceConfig.coroutineContext)

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val result = image) {
            is Resource.Loading -> Text("Loading Image")
            is Resource.Failure -> Text("Could not load image: ${result.exception.message}")
            is Resource.Success -> Image(
                painter = BitmapPainter(result.value.animate()),
                contentDescription = description,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
