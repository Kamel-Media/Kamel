package io.kamel.samples

/** Returns the `file://` url of a sample file. */
internal expect suspend fun getFileUrl(resourceFileName: String): String

/** Lets the user choose a file and returns its `file://` url, or null if cancelled. Null where it's not implemented. */
internal expect val chooseFile: (suspend () -> String?)?

public fun generateRandomImageUrl(seed: Int = (1..1000).random()): String = "https://picsum.photos/seed/$seed/500/500"