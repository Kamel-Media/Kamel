package io.kamel.core.decoder

import io.ktor.utils.io.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PeekableContentTest {

    private val bytes = ByteArray(200_000) { it.toByte() }

    @Test
    fun testPeekDoesNotConsume() = runTest {
        val channel = ByteReadChannel(bytes)
        val content = PeekableContent(channel)

        for (size in listOf(4, 0, PeekableContent.MaxPeekSize, 1024)) {
            assertContentEquals(bytes.copyOf(size), content.peek(size))
        }
        assertContentEquals(bytes, channel.toByteArray())
    }

    @Test
    fun testShortContent() = runTest {
        val channel = ByteReadChannel("abc")
        assertEquals("abc", PeekableContent(channel).peek().decodeToString())
        assertEquals("abc", channel.toByteArray().decodeToString())
    }

    @Test
    fun testEmptyContent() = runTest {
        assertEquals(0, PeekableContent(ByteReadChannel.Empty).peek().size)
        assertEquals(0, PeekableContent(ByteReadChannel(ByteArray(0))).peek().size)
    }

    @Test
    fun testTooLargePeek() = runTest {
        assertFailsWith<IllegalArgumentException> {
            PeekableContent(ByteReadChannel(bytes)).peek(PeekableContent.MaxPeekSize + 1)
        }
    }

    @Test
    fun testContentArrivingInParts() = runTest {
        val channel = ByteChannel()
        launch {
            for (start in bytes.indices step 10_000) {
                channel.writeFully(bytes, start, start + 10_000)
                channel.flush()
                delay(10)
            }
            channel.flushAndClose()
        }
        val content = PeekableContent(channel)

        assertContentEquals(bytes.copyOf(4), content.peek(4))
        assertContentEquals(bytes.copyOf(PeekableContent.MaxPeekSize), content.peek(PeekableContent.MaxPeekSize))
        assertContentEquals(bytes, channel.toByteArray())
    }

    @Test
    fun testShortContentArrivingInParts() = runTest {
        val channel = ByteChannel()
        launch {
            for (part in listOf("ab", "c")) {
                channel.writeStringUtf8(part)
                channel.flush()
                delay(10)
            }
            channel.flushAndClose()
        }

        assertEquals("abc", PeekableContent(channel).peek().decodeToString())
        assertEquals("abc", channel.toByteArray().decodeToString())
    }
}
