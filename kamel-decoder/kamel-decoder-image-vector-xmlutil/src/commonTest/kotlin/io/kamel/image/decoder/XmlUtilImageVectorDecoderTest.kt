package io.kamel.image.decoder

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.kamel.core.config.KamelConfig
import io.kamel.core.config.KamelConfigBuilder
import io.kamel.core.config.ResourceConfigBuilder
import io.kamel.image.config.imageVectorDecoder
import io.kamel.image.config.xmlUtilImageVectorDecoder
import io.ktor.utils.io.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class XmlUtilImageVectorDecoderTest {

    /** Checks that the vector is decoded, and that the default decoder gives the same result. */
    private fun testVector(content: String, attributes: String = "", check: (ImageVector) -> Unit = {}) = runTest {
        val xml = """<?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"
                android:width="24dp" android:height="48px" android:viewportWidth="12" android:viewportHeight="10.5" $attributes>
                <!-- comment -->
                $content
            </vector>"""

        suspend fun decode(addDecoder: KamelConfigBuilder.() -> Unit) = KamelConfig(addDecoder).decoders.single()
            .decode(
                ByteReadChannel(xml),
                ResourceConfigBuilder(coroutineContext).apply { density = Density(2f) }.build()
            ) as ImageVector

        val vector = decode { xmlUtilImageVectorDecoder() }
        assertEquals(24.dp, vector.defaultWidth)
        assertEquals(24.dp, vector.defaultHeight)
        assertEquals(12f, vector.viewportWidth)
        assertEquals(10.5f, vector.viewportHeight)
        check(vector)
        assertEquals(decode { imageVectorDecoder() }, vector)
    }

    @Test
    fun testPaths() = testVector(
        """
        <path android:pathData="M0,0h12v10z" android:fillColor="#083042"/>
        <path android:name="line" android:pathData="M1 1 L5 5" android:strokeColor="#80FF0000" android:strokeWidth="2"
            android:strokeLineCap="round" android:strokeLineJoin="bevel" android:strokeMiterLimit="4"
            android:strokeAlpha="0.5" android:trimPathStart="0.1" android:trimPathEnd="0.9" android:trimPathOffset="0.2"/>
        <path android:pathData="M0,0c1,1 2,2 3,0s1,-1 2,0a1,1 0 0 1 2,2z" android:fillColor="#ABC" android:fillType="evenOdd"
            android:fillAlpha="0.3"/>
        """
    ) { assertEquals(3, it.root.size) }

    @Test
    fun testGroups() = testVector(
        """
        <group android:name="outer" android:rotation="45" android:pivotX="6" android:pivotY="5" android:scaleX="2"
            android:scaleY="0.5" android:translateX="1" android:translateY="-1">
            <clip-path android:pathData="M0,0h6v6h-6z"/>
            <group><path android:pathData="M0,0h12v10z" android:fillColor="#000000"/></group>
        </group>
        <path android:pathData="M0,0h1v1z" android:fillColor="#FFFFFF"/>
        """
    ) { assertEquals(2, it.root.size) }

    @Test
    fun testGradients() = testVector(
        """
        <path android:pathData="M0,0h12v10z"><aapt:attr name="android:fillColor">
            <gradient android:type="linear" android:startX="0" android:startY="1" android:endX="12" android:endY="10"
                android:startColor="#FF0000" android:centerColor="#00FF00" android:endColor="#0000FF"/>
        </aapt:attr></path>
        <path android:pathData="M0,0h12v10z"><aapt:attr name="android:strokeColor">
            <gradient android:type="radial" android:centerX="6" android:centerY="5" android:gradientRadius="4"
                android:tileMode="mirror">
                <item android:offset="0.2" android:color="#FF0000"/><item android:color="#800000FF"/>
            </gradient>
        </aapt:attr></path>
        <path android:pathData="M0,0h12v10z"><aapt:attr name="android:fillColor">
            <gradient android:type="sweep" android:centerX="6" android:centerY="5" android:startColor="#FF0000"
                android:endColor="#0000FF"/>
        </aapt:attr></path>
        """
    ) { assertEquals(3, it.root.size) }

    // Only the default decoder supports autoMirrored, so it's not compared
    @Test
    fun testUnusedAttributes() = testVector(
        """<path android:pathData="M0,0h12v10z" android:fillColor="#083042"/>""",
        """android:tint="#FF0000" android:tintMode="multiply" android:alpha="0.5""""
    )
}
