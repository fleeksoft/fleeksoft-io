/*
 * Copyright (c) 1998, 2006, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedInputStream/Fill.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.bufferedinputstream

import com.fleeksoft.io.BufferedInputStream
import com.fleeksoft.io.InputStream
import kotlin.test.Test

class FillTest {

    @Test
    fun main() {
        for (i in 0..7) go(i)
    }

    /**
     * Test BufferedInputStream with an underlying source that always reads
     * shortFall fewer bytes than requested
     */
    private fun go(shortFall: Int) {
        val r: InputStream = BufferedInputStream(Source(shortFall), 10)
        val buf = ByteArray(8)

        val n1: Int = r.read(buf)
        val n2: Int = r.read(buf)
        println("Shortfall $shortFall: Read $n1, then $n2 bytes")
        if (n1 != buf.size) throw Exception("First read returned $n1")
        if (n2 != buf.size) throw Exception("Second read returned $n2")
    }

    /**
     * A simple InputStream that is always ready but may read fewer than the
     * requested number of bytes
     */
    internal class Source(var shortFall: Int) : InputStream() {
        var next: Byte = 0

        override fun read(): Int {
            return (next++).toInt()
        }

        override fun read(buf: ByteArray, off: Int, len: Int): Int {
            val n = len - shortFall
            for (i in off..<n) buf[i] = next++
            return n
        }

        override fun available(): Int {
            return Int.MAX_VALUE
        }

        override fun close() {
        }
    }
}
