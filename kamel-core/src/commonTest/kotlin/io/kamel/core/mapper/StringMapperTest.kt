package io.kamel.core.mapper

import io.ktor.http.*
import kotlin.test.Test
import kotlin.test.assertEquals

class StringMapperTest {

    private val stringMapper: Mapper<String, Url> = StringMapper

    @Test
    fun testHttpsUrl() {
        val url = stringMapper.map("https://www.example.com")

        assertEquals(Url("https://www.example.com"), url)
        assertEquals(URLProtocol.HTTPS.name, url.protocol.name)
    }

    @Test
    fun testHttpUrl() {
        val url = stringMapper.map("http://www.example.com")

        assertEquals(Url("http://www.example.com"), url)
        assertEquals(URLProtocol.HTTP.name, url.protocol.name)
    }

    @Test
    fun testFileWithSingleSlash() {
        val input = "file:/path/to/image.png"
        val expected = "file:///path/to/image.png"
        val url = stringMapper.map(input)
        assertEquals(expected, url.toString())
        assertEquals("file", url.protocol.name)
    }

    @Test
    fun testFileWithTripleSlash() {
        val input = "file:///path/to/image.png"
        val expected = "file:///path/to/image.png"
        val url = stringMapper.map(input)
        assertEquals(expected, url.toString())
        assertEquals("file", url.protocol.name)
    }

    // Ktor's Url always has an origin, so it adds one to paths. Fetchers such as resourcesFetcher only use the path.
    @Test
    fun testAbsoluteFilePath() {
        val url = stringMapper.map("/path/to/image.png")
        assertEquals("/path/to/image.png", url.encodedPath)
        assertEquals("http", url.protocol.name)
    }

    @Test
    fun testRelativeFilePaths() {
        val url = stringMapper.map("path/to/image.png")
        assertEquals("/path/to/image.png", url.encodedPath)
        assertEquals("http", url.protocol.name)
    }

}
