/*
 * Copyright (c) 1998, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedReader/Fill.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.bufferedreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.Reader
import kotlin.test.Test

class FillTest {
    /**
     * Test BufferedReader with an underlying source that always reads
     * shortFall fewer characters than requested
     */


    @Test
    fun main() {
        for (i in 0..7) go(i)
    }

    fun go(shortFall: Int) {
        val r = BufferedReader(Source(shortFall), 10)
        val cbuf = CharArray(8)

        val n1: Int = r.read(cbuf)
        val n2: Int = r.read(cbuf)
        println("Shortfall $shortFall: Read $n1, then $n2 chars")
        if (n1 != cbuf.size) throw Exception("First read returned $n1")
        if (n2 != cbuf.size) throw Exception("Second read returned $n2")
    }

    /**
     * A simple Reader that is always ready but may read fewer than the
     * requested number of characters
     */
    internal class Source(var shortFall: Int) : Reader() {
        var next: Char = 0.toChar()

        override fun read(cbuf: CharArray, off: Int, len: Int): Int {
            val n = len - shortFall
            for (i in off..<n) cbuf[i] = next++
            return n
        }

        override fun ready(): Boolean {
            return true
        }

        override fun close() {
        }
    }
}
