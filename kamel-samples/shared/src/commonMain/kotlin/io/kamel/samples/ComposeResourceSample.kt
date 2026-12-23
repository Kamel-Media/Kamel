package io.kamel.samples

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.kamel.core.config.KamelConfig
import io.kamel.core.config.takeFrom
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import io.kamel.image.config.Default
import io.kamel.image.config.LocalKamelConfig
import io.kamel.image.config.composeResourcesFetcher
import io.kamel.image.fetcher.composeDrawable
import io.kamel.samples.generated.resources.Res
import io.kamel.samples.generated.resources.allDrawableResources

private val composeResourcesConfig = KamelConfig {
    takeFrom(KamelConfig.Default)
    composeResourcesFetcher()
}

@Composable
internal fun ComposeResourceSample() {
    CompositionLocalProvider(LocalKamelConfig provides composeResourcesConfig) {
        LazyVerticalGrid(columns = GridCells.Adaptive(160.dp)) {
            items(Res.allDrawableResources.values.toList()) { drawable ->
                KamelImage(
                    { asyncPainterResource(composeDrawable(drawable)) },
                    contentDescription = "Compose resource",
                    modifier = Modifier.aspectRatio(1F),
                    onFailure = { throw it },
                )
            }
        }
    }
}
