package io.kamel.image.fetcher

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ResourceEnvironment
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
