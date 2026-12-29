package com.fleeksoft.io

import com.fleeksoft.io.exception.ReadOnlyBufferException
import kotlin.test.*

class BufferCompatibilityTest {
    @Test
    fun readOnlyBytesRejectWrites() {
        val bytes = byteArrayOf(1, 2)
        val view = ByteBufferFactory.wrap(bytes).asReadOnlyBuffer()
        assertFailsWith<ReadOnlyBufferException> { view.put(0, 9.toByte()) }
        assertEquals(1.toByte(), bytes[0])
    }

    @Test
    fun readOnlyCharsRejectWrites() {
        val chars = charArrayOf('a', 'b')
        val view = CharBufferFactory.wrap(chars).asReadOnlyBuffer()
        assertFailsWith<ReadOnlyBufferException> { view.put("xx") }
        assertEquals("ab", chars.concatToString())
    }

    @Test
    fun slicesRetainReadOnly() {
        assertTrue(ByteBufferFactory.allocate(2).asReadOnlyBuffer().sliceExt().isReadOnly())
    }

    @Test
    fun readOnlyCharsDoNotAdvertiseAnArray() {
        assertFalse(CharBufferFactory.allocate(2).asReadOnlyBuffer().hasArray())
    }

    @Test
    fun cannotSlicePastLimit() {
        val b = ByteBufferFactory.wrap(byteArrayOf(0, 1, 2, 3))
        b.setLimitExt(2)
        assertFailsWith<IndexOutOfBoundsException> { b.sliceExt(1, 2) }
    }

    @Test
    fun cannotSetPositionPastLimit() {
        val b = ByteBufferFactory.allocate(3)
        b.setLimitExt(2)
        assertFailsWith<IllegalArgumentException> { b.setPositionExt(3) }
    }

    @Test
    fun putBytesRespectsSourceSliceOffset() {
        val source = ByteBufferFactory.wrap("ABCDE".encodeToByteArray()).sliceExt(1, 3) as ByteBuffer
        val target = ByteBufferFactory.allocate(3)
        target.put(source)
        assertEquals("BCD", target.array().decodeToString())
    }

    @Test
    fun stringRespectsCharSliceOffset() {
        val source = CharBufferFactory.wrap("ABCDE".toCharArray())
        assertEquals("BCD", source.sliceExt(1, 3).toString())
    }

    @Test
    fun overlappingCharViewsCopyOriginalRange() {
        val chars = "ABCDE".toCharArray()
        val source = CharBufferFactory.wrap(chars, 0, 4)
        val target = CharBufferFactory.wrap(chars, 1, 4)
        target.put(source)
        assertEquals("AABCD", chars.concatToString())
    }

    @Test
    fun wrapMatchesJdkOverloads() {
        // Java wraps arrays by offset and length, sequences by start and exclusive end.
        val text = "ABCDE"
        val fromArray = CharBufferFactory.wrap(text.toCharArray(), 1, 2)
        val fromText = CharBufferFactory.wrap(text, 1, 2)
        assertEquals("BC", fromArray.toString())
        assertEquals("B" to true, fromText.toString() to fromText.isReadOnly())
    }

    @Test
    fun readOnlyViewsRejectBulkWritesAndCompactionWithoutMoving() {
        val bytes = ByteBufferFactory.allocate(4).asReadOnlyBuffer().sliceExt(1, 2) as ByteBuffer
        assertFalse(bytes.hasArray())
        assertFailsWith<ReadOnlyBufferException> { bytes.array() }
        assertFailsWith<ReadOnlyBufferException> { bytes.arrayOffset() }
        assertFailsWith<ReadOnlyBufferException> { bytes.put(byteArrayOf(1)) }
        assertFailsWith<ReadOnlyBufferException> { bytes.put(0, byteArrayOf(1)) }
        assertFailsWith<ReadOnlyBufferException> { bytes.put(bytes) }
        assertFailsWith<ReadOnlyBufferException> { bytes.put(-1, bytes, 0, 1) }
        assertFailsWith<ReadOnlyBufferException> { bytes.compact() }
        assertEquals(0, bytes.position())

        val chars = CharBufferFactory.allocate(4).asReadOnlyBuffer().sliceExt(1, 2) as CharBuffer
        assertFalse(chars.hasArray())
        assertFailsWith<ReadOnlyBufferException> { chars.array() }
        assertFailsWith<ReadOnlyBufferException> { chars.arrayOffset() }
        assertFailsWith<ReadOnlyBufferException> { chars.put('a') }
        assertFailsWith<ReadOnlyBufferException> { chars.put(0, 'a') }
        assertFailsWith<ReadOnlyBufferException> { chars.put(charArrayOf('a')) }
        assertFailsWith<ReadOnlyBufferException> { chars.put(0, charArrayOf('a')) }
        assertFailsWith<ReadOnlyBufferException> { chars.put(chars) }
        assertFailsWith<ReadOnlyBufferException> { chars.put(-1, chars, 0, 1) }
        assertFailsWith<ReadOnlyBufferException> { chars.compact() }
        assertEquals(0, chars.position())
    }

    @Test
    fun sequenceViewStaysLiveAndHasNoArray() {
        val text = StringBuilder("ABCDE")
        val view = CharBufferFactory.wrap(text, 1, 4)
        val child = view.sliceExt().sliceExt(1, 2) as CharBuffer
        text[2] = 'x'
        assertFalse(view.hasArray())
        assertEquals(5, view.capacity())
        assertEquals(1, view.position())
        assertEquals(4, view.limit())
        assertEquals("BxD", view.toString())
        assertEquals("xD", child.duplicateExt().toString())
        assertFailsWith<UnsupportedOperationException> { view.array() }
        assertFailsWith<ReadOnlyBufferException> { child.put('z') }
        val dst = CharBufferFactory.allocate(2)
        dst.put(child)
        assertEquals("xD", dst.flipExt().toString())
        assertEquals(1, view.position())
    }

    @Test
    fun absoluteCopiesRespectBothViewsAndPreservePositions() {
        val bytes = "ABCDE".encodeToByteArray()
        val src = ByteBufferFactory.wrap(bytes).asReadOnlyBuffer().sliceExt(1, 3) as ByteBuffer
        val dst = ByteBufferFactory.wrap(bytes).sliceExt(2, 3) as ByteBuffer
        dst.put(0, src, 0, 3)
        assertEquals("ABBCD", bytes.decodeToString())
        assertEquals(0, src.position())
        assertEquals(0, dst.position())

        val chars = "ABCDE".toCharArray()
        val from = CharBufferFactory.wrap(chars).asReadOnlyBuffer().sliceExt(1, 3) as CharBuffer
        val to = CharBufferFactory.wrap(chars).sliceExt(2, 3) as CharBuffer
        to.put(0, from, 0, 3)
        assertEquals("ABBCD", chars.concatToString())
        assertEquals(0, from.position())
        assertEquals(0, to.position())
    }

    @Test
    fun invalidRangesAndSelfCopiesLeaveStateUnchanged() {
        val view = CharBufferFactory.allocate(3)
        view.setPositionExt(1).markExt().setLimitExt(2)
        assertFailsWith<IllegalArgumentException> { view.setPositionExt(3) }
        assertFailsWith<IndexOutOfBoundsException> { view.sliceExt(1, Int.MAX_VALUE) }
        assertFailsWith<IllegalArgumentException> { view.put(view) }
        assertEquals(1, view.resetExt().position())
        val bytes = ByteBufferFactory.allocate(2)
        assertFailsWith<IllegalArgumentException> { bytes.put(bytes) }
        assertEquals(0, bytes.position())
        assertFailsWith<IndexOutOfBoundsException> { CharBufferFactory.wrap("abc", 2, 1) }
        assertFailsWith<IndexOutOfBoundsException> { CharBufferFactory.wrap(charArrayOf('a'), 1, 1) }
        assertFailsWith<IndexOutOfBoundsException> { ByteBufferFactory.wrap(byteArrayOf(1), 1, Int.MAX_VALUE) }
        assertEquals("b", CharBufferFactory.wrap("ab".toCharArray(), off = 1).toString())
        assertEquals(1, ByteBufferFactory.wrap(byteArrayOf(1, 2), off = 1).remaining())
    }

    @Test
    fun defaultSkipCanReachEofWithLargeCount() = checkLargeSkip(Long.MAX_VALUE)

    @Test
    fun skipDoesNotAskForZeroLengthReads() = checkLargeSkip(1L shl 32)

    private fun checkLargeSkip(limit: Long) {
        val reader = object : Reader() {
            val content = StringReader("abc")
            override fun read(cbuf: CharArray, off: Int, len: Int): Int {
                check(len > 0) { "Skip loop requested an empty read" }
                return content.read(cbuf, off, len)
            }
            override fun close() = content.close()
        }
        assertEquals(3L, reader.skip(limit))
    }
}
