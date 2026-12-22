package io.kamel.samples

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import io.kamel.core.config.KamelConfig
import io.kamel.core.config.takeFrom
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import io.kamel.image.config.Default
import io.kamel.image.config.LocalKamelConfig
import io.kamel.image.config.composeResourcesFetcher
import io.kamel.image.fetcher.ComposeDrawable
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.rememberResourceEnvironment

private val composeResourcesConfig = KamelConfig {
    takeFrom(KamelConfig.Default)
    composeResourcesFetcher()
}

@Composable
internal fun ComposeResourceSample(resource: DrawableResource, extension: String) {
    val environment = rememberResourceEnvironment()
    CompositionLocalProvider(LocalKamelConfig provides composeResourcesConfig) {
        KamelImage(
            { asyncPainterResource(ComposeDrawable(resource, environment, extension)) },
            contentDescription = "Compose resource",
            modifier = Modifier.fillMaxSize(),
            onFailure = { throw it },
        )
    }
}
