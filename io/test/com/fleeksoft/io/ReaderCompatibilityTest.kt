package com.fleeksoft.io

import kotlin.test.*

class ReaderCompatibilityTest {
    @Test
    fun noBufferedInputIsNotReadyByDefault() {
        val input = object : InputStream() {
            override fun read(): Int = error("A readiness check must not block on read")
        }
        InputStreamReader(input).use { assertFalse(it.ready()) }
    }

    @Test
    fun bufferedCharactersAreReady() {
        InputStreamReader(ByteArrayInputStream("abcd".encodeToByteArray())).use {
            assertEquals(2, it.read(CharArray(2)))
            assertTrue(it.ready())
        }
    }
}
