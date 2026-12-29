package com.fleeksoft.io.okio

import com.fleeksoft.io.ByteArrayInputStream
import com.fleeksoft.io.exception.IOException
import com.fleeksoft.io.InputStream
import okio.Buffer
import okio.Source
import okio.Timeout
import kotlin.test.*

class OkioAdapterTest {
    @Test
    fun zeroAvailableDoesNotMeanEof() {
        val input = object : InputStream() {
            private val bytes = ByteArrayInputStream("abc".encodeToByteArray())
            override fun read() = bytes.read()
        }
        val sink = Buffer()
        assertEquals(3L, input.asSource().read(sink, 3))
        assertEquals("abc", sink.readUtf8())
    }

    @Test
    fun shortReadOnlyAppendsBytesRead() {
        val input = object : InputStream() {
            private val bytes = ByteArrayInputStream("abc".encodeToByteArray())
            override fun read() = bytes.read()
            override fun available() = bytes.available()
            override fun read(bytes: ByteArray, off: Int, len: Int) =
                this.bytes.read(bytes, off, minOf(len, 1))
        }
        val sink = Buffer()
        val count = input.asSource().read(sink, 3)
        assertEquals(listOf(97.toByte()), sink.readByteArray().toList(), "returned $count")
        assertEquals(1L, count)
    }

    @Test
    fun largePositiveLimitWorks() {
        val source = ByteArrayInputStream(byteArrayOf(1)).asSource()
        assertEquals(1L, source.read(Buffer(), Long.MAX_VALUE))
    }

    @Test
    fun mostRecentMarkWins() {
        val input = (Buffer().writeUtf8("abc") as Source).asInputStream()
        input.mark(8)
        assertEquals('a'.code, input.read())
        input.mark(8)
        assertEquals('b'.code, input.read())
        input.reset()
        assertEquals('b'.code, input.read())
    }

    @Test
    fun repeatedResetReplaysBulkReadsAndSkips() {
        val input = (Buffer().writeUtf8("abc") as Source).asInputStream()
        input.use {
            assertTrue(it.markSupported())
            assertFailsWith<IOException> { it.reset() }
            it.mark(8)
            assertEquals(1L, it.skip(1))
            assertEquals('b'.code, it.read())
            it.reset()
            assertEquals("abc", it.readAllBytes().decodeToString())
            assertEquals(0, it.read(ByteArray(0)))
            it.reset()
            val dst = ByteArray(4)
            assertEquals(3, it.read(dst, 1, 3))
            assertEquals("abc", dst.decodeToString(1))
        }
    }

    @Test
    fun closeWhileMarkedClosesOriginal() {
        var closed = false
        val source = object : Source {
            override fun read(sink: Buffer, byteCount: Long) = -1L
            override fun timeout() = Timeout.NONE
            override fun close() { closed = true }
        }
        source.asInputStream().use { it.mark(8) }
        assertTrue(closed)
    }
}
