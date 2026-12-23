# Kamel

[![Version](https://img.shields.io/maven-central/v/media.kamel/kamel-core?label=version&color=blue)](https://search.maven.org/search?q=media.kamel)
[![Snapshot](https://img.shields.io/nexus/s/media.kamel/kamel-core?label=snapshot&server=https%3A%2F%2Fs01.oss.sonatype.org)](https://s01.oss.sonatype.org/content/repositories/snapshots/media/kamel/)
[![License](https://img.shields.io/github/license/alialbaali/kamel)](http://www.apache.org/licenses/LICENSE-2.0)
[![Kotlin](https://img.shields.io/badge/kotlin-v2.5.0-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-v1.13.0-blue)](https://github.com/JetBrains/compose-multiplatform)

Kamel is an asynchronous media loading library for [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform). It provides a simple, customizable and
efficient way to load, cache, decode and display images in your application. By default, it uses
Ktor client for loading resources.

## Table of contents

- [Setup](#setup)
    - [Default (Easy)](#default-setup)
    - [Granular Dependencies (Advanced)](#granular-setup)
- [Usage](#usage)
    - [Loading an image resource](#loading-an-image-resource)
        - [Platform specific implementations](#platform-specific-implementations)
            - [Desktop only implementations](#desktop-only-implementations)
            - [Android only implementations](#android-only-implementations)
    - [Configuring an image resource](#configuring-an-image-resource)
    - [Displaying an image resource](#displaying-an-image-resource)
        - [Crossfade animation](#crossfade-animation)
    - [Configuring Kamel](#configuring-kamel)
        - [XML vector decoder](#xml-vector-decoder)
        - [Memory cache size (number of entries to cache)](#memory-cache-size-number-of-entries-to-cache)
        - [Disk cache size (in bytes)](#disk-cache-size-in-bytes)
    - [Applying Kamel configuration](#applying-kamel-configuration)
- [Contributions](#contributions)
- [License](#license)

## Setup

Kamel is published on Maven Central:

```kotlin
repositories {
    mavenCentral()
    // ...
}
```

#### Default Setup

Add the dependency to the common source-set or to any platform source-set:

```kotlin
kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation("media.kamel:kamel-image-default:1.1.0")
                // no need to specify ktor engines, one is included for each target
                // ...
            }
        }
    }
}
```

#### Granular Setup

For a more granular setup, you can choose which modules to include in your project to limit transitive dependencies:

```kotlin
kotlin {
    sourceSets {
        commonMain {
            dependencies {
                // core module (required)
                implementation("media.kamel:kamel-image:1.1.0")
                
                // Note: When using `kamel-image` a ktor engine is not included.
                // To fetch remote images you also must ensure you add your own 
                // ktor engine for each target.
                
                // optional modules (choose what you need and add them to your kamel config)
                implementation("media.kamel:kamel-decoder-image-bitmap:1.1.0")
                implementation("media.kamel:kamel-decoder-image-bitmap-resizing:1.1.0") // android only right now
                implementation("media.kamel:kamel-decoder-image-vector:1.1.0")
                implementation("media.kamel:kamel-decoder-svg-batik:1.1.0")
                implementation("media.kamel:kamel-decoder-svg-std:1.1.0")
                implementation("media.kamel:kamel-decoder-animated-image:1.1.0") // .gif support

                // optional fetcher for compose multiplatform resources
                implementation("media.kamel:kamel-fetcher-resources-cmp:1.1.0")
                // ...
            }
        }

        jvmMain {
            dependencies {
                // optional modules (choose what you need and add them to your kamel config)
                implementation("media.kamel:kamel-fetcher-resources-jvm:1.1.0")
                // ...
            }
        }

        androidMain {
            dependencies {
                // optional modules (choose what you need and add them to your kamel config)
                implementation("media.kamel:kamel-fetcher-resources-android:1.1.0")
                // ...
            }
        }
    }
}
```

##### Granular Setup: Ktor HttpClient Engine 

When using `kamel-image` ktor engines are not included per target.
In order to fetch remote images you also must ensure you add your own ktor engine for each target.
You can find the available engines [here](https://ktor.io/docs/http-client-engines.html).

## Usage

### Loading an image resource

To load an image asynchronously, you can use ```asyncPainterResource``` composable, it can load
images from different data sources:

```kotlin
// String
asyncPainterResource(data = "https://www.example.com/image.jpg")
asyncPainterResource(data = "file:///path/to/image.png")

// Ktor Url
asyncPainterResource(data = Url("https://www.example.com/image.jpg"))

// URI
asyncPainterResource(data = URI("https://www.example.com/image.png"))

// File (JVM, Native)
asyncPainterResource(data = File("/path/to/image.png"))

// File (JS)
asyncPainterResource(data = File(org.w3c.files.File(arrayOf(blob), "/path/to/image.png")))

// URL
asyncPainterResource(data = URL("https://www.example.com/image.jpg"))

// and more...
```

On web, `file://` URLs are looked up in the
[origin private file system](https://fs.spec.whatwg.org/#origin-private-file-system), then requested
from the server hosting the page.

`asyncPainterResource` can be used to load SVG, XML, JPEG, and PNG by default depending on the
platform implementation. The format is detected from the content of the image, so URLs
don't need a file extension.

`asyncPainterResource` returns a `Resource<Painter>` object which can be used to display the image
using `KamelImage` composable.

#### Platform specific implementations

Since there isn't any shared resource system between Android and Desktop, some implementations (e.g.
fetchers and mappers) are only available for a specific platform:

#### Desktop only implementations

To load an image file from desktop application resources, you have to add `resourcesFetcher` to
the `KamelConfig`:

```kotlin
val desktopConfig = KamelConfig {
    takeFrom(KamelConfig.Default)
    // Available only on Desktop.
    resourcesFetcher()
    // Available only on Desktop.
    // An alternative svg decoder
    batikSvgDecoder()
}
```

Assuming there's an `image.png` file in the `/resources` directory in the project:

```kotlin
CompositionLocalProvider(LocalKamelConfig provides desktopConfig) {
    asyncPainterResource("image.png")
}
```

#### Android only implementations

To load an image file from android application resources, you have to add `resourcesFetcher`
and `resourcesIdMapper` to the `KamelConfig`:

```kotlin
val context: Context = LocalContext.current

val androidConfig = KamelConfig {
    takeFrom(KamelConfig.Default)
    // Available only on Android.
    resourcesFetcher(context)
    // Available only on Android.
    resourcesIdMapper(context)
}
```

Assuming there's an `image.png` file in the `/res/raw` directory in the project:

```kotlin
CompositionLocalProvider(LocalKamelConfig provides androidConfig) {
    asyncPainterResource(R.raw.image)
}
```

#### Compose Multiplatform resources

To load an image from Compose Multiplatform resources, you have to add `composeResourcesFetcher` to
the `KamelConfig`:

```kotlin
val composeResourcesConfig = KamelConfig {
    takeFrom(KamelConfig.Default)
    composeResourcesFetcher()
}

CompositionLocalProvider(LocalKamelConfig provides composeResourcesConfig) {
    asyncPainterResource(composeDrawable(Res.drawable.image))
}
```

### Configuring an image resource

```asyncPainterResource``` supports configuration using a trailing lambda:

```kotlin
val painterResource: Resource<Painter> = asyncPainterResource("https://www.example.com/image.jpg") {

    // CoroutineContext to be used while loading the image.
    coroutineContext = Job() + Dispatcher.IO

    // Customizes HTTP request
    requestBuilder { // this: HttpRequestBuilder
        header("Key", "Value")
        parameter("Key", "Value")
        cacheControl(CacheControl.MAX_AGE)
    }

}
```

### Displaying an image resource

```KamelImage``` is a composable function that takes a ```Resource<Painter>``` object, display it
and provide extra functionality:

```kotlin
KamelImage(
    resource = painterResource,
    contentDescription = "Profile",
)
```

```KamelImage``` can also be used to get the ```exception``` using ```onFailure```,
and ```progress``` using ```onLoading``` parameters, to display a snackbar or a progress indicator,
depending on the case:

```kotlin
val coroutineScope = rememberCoroutineScope()
val snackbarHostState = remember { SnackbarHostState() }
Box {
    KamelImage(
        resource = painterResource,
        contentDescription = "Profile",
        onLoading = { progress -> CircularProgressIndicator(progress) },
        onFailure = { exception ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = exception.message.toString(),
                    actionLabel = "Hide",
                    duration = SnackbarDuration.Short
                )
            }
        }
    )
    SnackbarHost(hostState = snackbarHostState, modifier = Modifier.padding(16.dp))
}
```

You can also provide your own custom implementation using a simple when expression:

```kotlin
when (val resource = asyncPainterResource("https://www.example.com/image.jpg")) {
    is Resource.Loading -> {
        Text("Loading...")
    }
    is Resource.Success -> {
        val painter: Painter = resource.value
        Image(painter, contentDescription = "Profile")
    }
    is Resource.Failure -> {
        log(resource.exception)
        val fallbackPainter = painterResource("/path/to/fallbackImage.jpg")
        Image(fallbackPainter, contentDescription = "Profile")
    }
}
```

#### Crossfade animation

You can enable, disable or customize crossfade (fade-in) animation through the ```animationSpec```
parameter. Setting ```animationSpec``` to `null` will disable the animation:

```kotlin
KamelImage(
    resource = imageResource,
    contentDescription = "Profile",
    // null by default
    animationSpec = tween(),
)
```

### Configuring Kamel

The default implementation is ```KamelConfig.Default```. If you wish to configure it, you can do it
the following way:

```kotlin
val customKamelConfig = KamelConfig {
    // Copies the default implementation if needed
    takeFrom(KamelConfig.Default)

    // Sets the number of images to cache
    imageBitmapCacheSize = DefaultCacheSize

    // adds an ImageBitmapDecoder
    imageBitmapDecoder()

    // adds an ImageVectorDecoder (XML)
    imageVectorDecoder()

    // adds an SvgDecoder (SVG)
    svgDecoder()

    // adds a FileFetcher
    fileFetcher()

    
    // Configures Ktor HttpClient
    httpUrlFetcher {
        // httpCache is defined in kamel-core and configures the ktor client 
        // to install a HttpCache feature with the implementation provided by Kamel.
        // The size of the cache can be defined in Bytes.
        httpCache(10 * 1024 * 1024  /* 10 MiB */)

        defaultRequest {
            url("https://www.example.com/")
            cacheControl(CacheControl.MaxAge(maxAgeSeconds = 10000))
        }

        install(HttpRequestRetry) {
            maxRetries = 3
            retryIf { httpRequest, httpResponse ->
                !httpResponse.status.isSuccess()
            }
        }

        // Requires adding "io.ktor:ktor-client-logging:$ktor_version"
        Logging {
            level = LogLevel.INFO
            logger = Logger.SIMPLE
        }
    }

    // more functionality available.
}

```

#### Multiple decoders

You can register several decoders with the same output type, such as one `Decoder<ImageBitmap>` per file format.
Override `canDecode` to tell Kamel which images a decoder is for, and register format-specific decoders after general
ones, since the last matching decoder is used:

```kotlin
object MyFormatDecoder : Decoder<ImageBitmap> {
    override val outputKClass = ImageBitmap::class
    override suspend fun canDecode(content: PeekableContent): Boolean =
        content.peek(4).decodeToString() == "MYFT" // the file signature
    override suspend fun decode(channel: ByteReadChannel, resourceConfig: ResourceConfig): ImageBitmap = TODO()
}

KamelConfig {
    takeFrom(KamelConfig.Default) // decodes everything else
    decoder(MyFormatDecoder)
}
```

If you don't use the default SVG, XML or GIF decoder, your own decoder for that type has to override `canDecode`.
Otherwise, Kamel loads those images as bitmaps.

#### XML vector decoder

`imageVectorDecoder`, which is part of `KamelConfig.Default`, uses the decoder of Compose Multiplatform resources. The
XML parser that Kamel used before on Android, iOS, macOS and web is available in an optional module, starting with the
next release:

```kotlin
implementation("media.kamel:kamel-decoder-image-vector-xmlutil:<version>")
```

```kotlin
KamelConfig {
    takeFrom(KamelConfig.Default)
    xmlUtilImageVectorDecoder()
}
```

It ignores `android:autoMirrored`.

#### Memory cache size (number of entries to cache)

Kamel provides a generic `Cache<K,V>` interface, the default implementation uses LRU memory cache
mechanism backed by `LinkedHashMap`. You can provide a number of entries to cache for each type like
so:

```kotlin
KamelConfig {
    // 100 by default
    imageBitmapCacheSize = 500
    // 100 by default
    imageVectorCacheSize = 300
    // 100 by default
    svgCacheSize = 200
}
```

#### Disk cache size (in bytes)

Kamel can create a persistent disk cache for images by implementing ktor's `CacheStorage` feature.
The default config `KamelConfig.Default` installs this feature with a 10 MiB disk cache size.
The underlying disk cache is based on coil's multiplatform `DiskLruCache` implementation.

```kotlin
KamelConfig {
    httpFetcher {
        // The size of the cache can be defined in bytes. Or DefaultHttpCacheSize (10 MiB) can be used. 
        httpCache(DefaultHttpCacheSize)
    }
}
```

### Applying Kamel configuration

You can use ```LocalKamelConfig``` to apply your custom configuration:

```kotlin
CompositionLocalProvider(LocalKamelConfig provides customKamelConfig) {
    asyncPainterResource("image.jpg")
}
```

## Contributions

Contributions are always welcome!. If you'd like to contribute, please feel free to create a PR or
open an issue.

## License

```
Copyright 2021 Ali Albaali

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
