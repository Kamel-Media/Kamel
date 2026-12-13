package io.kamel.image.config

import io.kamel.core.config.KamelConfigBuilder
import io.kamel.image.fetcher.composeDrawableFetcher

/** Adds the Compose drawable resource fetcher to the configuration. */
public fun KamelConfigBuilder.composeResourcesFetcher(): Unit = composeDrawableFetcher()
