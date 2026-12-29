/*
 * Copyright (c) 2021, 2022, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/InputStreamReader/ReadCharBuffer.java.
// Changes recorded on 2024-10-29, 2024-10-31, 2026-12-29.

package com.fleeksoft.io.inputstreamreader

import com.fleeksoft.charset.Charsets
import com.fleeksoft.charset.CodingErrorActionValue
import com.fleeksoft.charset.Platform
import com.fleeksoft.charset.isJvmOrAndroid
import com.fleeksoft.charset.toByteArray
import com.fleeksoft.io.*
import kotlin.test.Test
import kotlin.test.assertEquals

class ReadCharBufferTest {
    @Test
    fun main() {
        createBuffers().forEach { charBuffers ->
            charBuffers.forEach { buffer ->
                read(buffer)
            }
        }
    }

    fun createBuffers(): Array<Array<CharBuffer>> {
        // test both on-heap and off-heap buffers as they make use different code paths
        return arrayOf(
            arrayOf(CharBufferFactory.allocate(BUFFER_SIZE)),
        )
    }

    private fun fillBuffer(buffer: CharBuffer) {
        val filler = CharArray(BUFFER_SIZE)
        filler.fill('x')
        buffer.put(filler)
        buffer.clearExt()
    }

    fun read(buffer: CharBuffer) {
        fillBuffer(buffer)

        val charset = Charsets.forName("US-ASCII")
        InputStreamReader(ByteArrayInputStream("ABCDEFGHIJKLMNOPQRTUVWXYZ".toByteArray(charset)), charset).use { reader ->
            buffer.setLimitExt(7)
            buffer.setPositionExt(1)
            assertEquals(reader.read(buffer), 6)
            assertEquals(buffer.position(), 7)
            assertEquals(buffer.limit(), 7)

            buffer.setLimitExt(16)
            buffer.setPositionExt(8)
            assertEquals(reader.read(buffer), 8)
            assertEquals(buffer.position(), 16)
            assertEquals(buffer.limit(), 16)
        }
        buffer.clearExt()
        assertEquals(buffer.toString(), "xABCDEFxGHIJKLMNxxxxxxxx")
    }

    @Test
    fun readLeftover() {
        if (Platform.isJvmOrAndroid()) {
            // FIXME: allow this from jdk21
            return
        }
        val b = byteArrayOf('a'.code.toByte(), 'b'.code.toByte(), 0xC2.toByte())
        val bais = ByteArrayInputStream(b)
        val r = InputStreamReader(bais, Charsets.UTF8.newDecoder().onMalformedInput(CodingErrorActionValue.IGNORE))
        var n: Int = r.read()
        assertEquals(n.toChar(), 'a')
        val c = CharArray(3)
        n = r.read(c, 0, 3)
        assertEquals(n, 1)
        assertEquals(c[0], 'b')
        n = r.read()
        assertEquals(n, -1)
    }

    companion object {
        private const val BUFFER_SIZE = 24
    }
}
