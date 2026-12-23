package io.kamel.samples

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import kotlinx.coroutines.launch


@Composable
internal fun UrlFileSample(resourceFileName: String) {
    val scope = rememberCoroutineScope()
    var url: String? by remember { mutableStateOf(null) }

    LaunchedEffect(resourceFileName) {
        url = getFileUrl(resourceFileName)
    }

    Column {
        chooseFile?.let { chooseFile ->
            Button(onClick = { scope.launch { chooseFile()?.let { url = it } } }) { Text("Choose image") }
        }
        url?.let { url ->
            Text(url)
            KamelImage({ asyncPainterResource(url) },
                contentDescription = url,
                modifier = Modifier.fillMaxSize(),
                onFailure = { throw it })
        }
    }
}
