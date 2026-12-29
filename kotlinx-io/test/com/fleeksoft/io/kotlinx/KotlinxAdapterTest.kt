package com.fleeksoft.io.kotlinx

import com.fleeksoft.io.ByteArrayInputStream
import com.fleeksoft.io.exception.IOException
import com.fleeksoft.io.ByteBufferFactory
import kotlinx.io.buffered
import kotlinx.io.Buffer
import kotlinx.io.RawSource
import kotlinx.io.writeString
import kotlin.test.*

class KotlinxAdapterTest {
    @Test
    fun largePositiveLimitWorks() {
        val source = ByteArrayInputStream(byteArrayOf(1)).asSource()
        assertEquals(1L, source.readAtMostTo(Buffer(), Long.MAX_VALUE))
    }

    @Test
    fun readingOneByteDoesNotRequireAnotherRead() {
        var sent = false
        val source = object : RawSource {
            override fun readAtMostTo(sink: Buffer, byteCount: Long): Long {
                if (byteCount == 0L) return 0L
                check(!sent) { "A second read would block with one byte already available" }
                sink.writeByte(42)
                sent = true
                return 1L
            }
            override fun close() {}
        }.buffered()
        source.use {
            assertEquals(0, it.readAtMostTo(ByteBufferFactory.allocate(0)))
            assertFalse(sent)
            val target = ByteBufferFactory.allocate(1)
            assertEquals(1, it.readAtMostTo(target))
            assertEquals(42.toByte(), target.get(0))
        }
    }

    @Test
    fun mostRecentMarkWins() {
        val input = Buffer().apply { writeString("abc") }.asInputStream()
        input.mark(8)
        assertEquals('a'.code, input.read())
        input.mark(8)
        assertEquals('b'.code, input.read())
        input.reset()
        assertEquals('b'.code, input.read())
    }

    @Test
    fun repeatedResetReplaysBulkReadsAndSkips() {
        val input = Buffer().apply { writeString("abc") }.asInputStream()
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
        val source = object : RawSource {
            override fun readAtMostTo(sink: Buffer, byteCount: Long) = -1L
            override fun close() { closed = true }
        }
        source.asInputStream().use { it.mark(8) }
        assertTrue(closed)
    }
}
