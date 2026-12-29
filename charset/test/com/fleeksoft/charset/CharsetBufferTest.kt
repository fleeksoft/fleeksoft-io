package com.fleeksoft.charset

import com.fleeksoft.io.ByteBufferFactory
import com.fleeksoft.io.CharBufferFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CharsetBufferTest {
    @Test
    fun decodeWithOffsetConsumesRemainingBytes() {
        val bytes = "ABC".encodeToByteArray()
        assertEquals("BC", bytes.decodeToString(Charsets.UTF8, off = 1))
        assertEquals("", bytes.decodeToString(Charsets.UTF8, off = bytes.size))
        assertEquals("B", bytes.decodeToString(Charsets.UTF8, off = 1, len = 1))
    }

    @Test
    fun utf8RoundTripsSequenceAndReadOnlyBytes() {
        val text = "Aé中😀"
        val chars = CharBufferFactory.wrap("_${text}_", 1, text.length + 1)
        val encoded = Charsets.UTF8.encode(chars)
        val bytes = ByteArray(encoded.remaining())
        encoded.get(bytes)
        assertContentEquals(text.encodeToByteArray(), bytes)
        assertEquals(chars.limit(), chars.position())
        val source = ByteBufferFactory.wrap(byteArrayOf(0) + bytes, 1, bytes.size).asReadOnlyBuffer()
        assertEquals(text, Charsets.UTF8.decode(source).toString())
        assertEquals(source.limit(), source.position())
    }

    @Test
    fun readOnlyUtf8StopsAtFirstUnconsumedByte() {
        val decoder = Charsets.UTF8.newDecoder()
        val output = CharBufferFactory.allocate(2)
        val source = ByteBufferFactory.wrap("A😀".encodeToByteArray()).asReadOnlyBuffer()
        assertTrue(decoder.decode(source, output, false).isOverflow())
        assertEquals(1, source.position())
        assertEquals(1, output.position())

        val partial = ByteBufferFactory.wrap(byteArrayOf(0xe2.toByte(), 0x82.toByte())).asReadOnlyBuffer()
        assertTrue(decoder.decode(partial, output, false).isUnderflow())
        assertEquals(0, partial.position())

        val invalid = ByteBufferFactory.wrap(byteArrayOf(0xe2.toByte(), 0x82.toByte(), 0)).asReadOnlyBuffer()
        val result = decoder.decode(invalid, output, true)
        assertTrue(result.isMalformed())
        assertEquals(2, result.length())
        assertEquals(0, invalid.position())
    }
}
