package com.fleeksoft.io.kotlinx.bufferedreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.kotlinx.asInputStream
import com.fleeksoft.io.reader
import kotlinx.io.Buffer
import kotlinx.io.writeString
import kotlin.test.Test
import kotlin.test.assertEquals

class BigMark {
    @Test
    fun main() {
        // A large read-ahead limit must not cause an immediate allocation of that size.
        val input = Buffer().apply { writeString("first\nsecond\n") }
        BufferedReader(input.asInputStream().reader(), 100).use { reader ->
            reader.mark(200)
            assertEquals("first", reader.readLine())
            reader.mark(Int.MAX_VALUE)
            assertEquals("second", reader.readLine())
        }
    }
}
