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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/Reader/ReadIntoReadOnlyBuffer.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.reader

import com.fleeksoft.io.*
import com.fleeksoft.io.exception.ReadOnlyBufferException
import kotlin.test.Test

/*
 * @test
 * @bug 8266078
 * @summary Tests that attempting to read into a read-only CharBuffer
 *          does not advance the Reader position
 * @run main ReadIntoReadOnlyBuffer
 */
class ReadIntoReadOnlyBufferTest {

    @Test
    fun main() {
        var buf: CharBuffer = CharBufferFactory.allocate(8).asReadOnlyBuffer()
        var r = StringReader(THE_STRING)
        read(r, buf)
    }

    private fun read(r: Reader, b: CharBuffer) {
        try {
            r.read(b)
            throw RuntimeException("ReadOnlyBufferException expected")
        } catch (expected: ReadOnlyBufferException) {
        }

        val c = CharArray(3)
        val n: Int = r.read(c)
        if (n != c.size) {
            throw RuntimeException("Expected " + c.size + ", got " + n)
        }

        val s = c.concatToString()
        if (s != THE_STRING) {
            throw RuntimeException("Expected $THE_STRING, got $s")
        }
    }

    companion object {
        private val THE_STRING = "123"
    }
}
