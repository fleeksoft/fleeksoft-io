/*
 * Copyright (c) 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/CharArrayReader/ReadCharBuffer.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.chararrayreader

import com.fleeksoft.io.CharArrayReader
import com.fleeksoft.io.CharBuffer
import com.fleeksoft.io.CharBufferFactory
import com.fleeksoft.io.clearExt
import com.fleeksoft.io.setLimitExt
import com.fleeksoft.io.setPositionExt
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
        // test both on-heap and off-heap buffers as they may use different code paths
        return arrayOf(
            arrayOf(CharBufferFactory.allocate(BUFFER_SIZE))
        )
    }

    fun read(buffer: CharBuffer) {
        fillBuffer(buffer)

        CharArrayReader("ABCD".toCharArray()).use { reader ->
            buffer.setLimitExt(3)
            buffer.setPositionExt(1)
            assertEquals(reader.read(buffer), 2)
            assertEquals(buffer.position(), 3)
            assertEquals(buffer.limit(), 3)

            buffer.setLimitExt(7)
            buffer.setPositionExt(4)
            assertEquals(reader.read(buffer), 2)
            assertEquals(buffer.position(), 6)
            assertEquals(buffer.limit(), 7)
            assertEquals(reader.read(buffer), -1)
        }
        buffer.clearExt()
        assertEquals(buffer.toString(), "xABxCDx")
    }

    private fun fillBuffer(buffer: CharBuffer) {
        val filler = CharArray(BUFFER_SIZE)
        filler.fill('x')
        buffer.put(filler)
        buffer.clearExt()
    }

    companion object {
        private const val BUFFER_SIZE = 7
    }
}
