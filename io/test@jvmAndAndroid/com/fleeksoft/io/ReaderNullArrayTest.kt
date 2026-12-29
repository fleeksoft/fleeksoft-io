package com.fleeksoft.io

import kotlin.test.Test
import kotlin.test.assertFailsWith

// Only the Java platform types allow a null argument to reach these APIs.
class ReaderNullArrayTest {
    @Test
    fun charArrayReaderRejectsNullArray() {
        assertFailsWith<NullPointerException> { CharArrayReader(null, 0, 1) }
    }

    @Test
    fun readRejectsNullArray() {
        val readers = listOf(
            StringReader("a"),
            BufferedReader(StringReader("a")),
            CharArrayReader(charArrayOf('a')),
            InputStreamReader(ByteArrayInputStream(byteArrayOf(97))),
            PushbackReader(StringReader("a"), 2)
        )
        for (reader in readers) {
            reader.use {
                assertFailsWith<NullPointerException> { it.read(null, 0, 1) }
            }
        }
    }
}
