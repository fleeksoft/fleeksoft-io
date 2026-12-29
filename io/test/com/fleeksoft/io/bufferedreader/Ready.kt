/*
 * Copyright (c) 2000, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedReader/Ready.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.bufferedreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.Reader
import kotlin.test.Test

class ReadyTest {

    @Test
    fun main() {
        var reader: BufferedReader?
        val strings = arrayOf<String?>(
            "LF-Only\n",
            "LF-Only\n",
            "CR/LF\r\n",
            "CR/LF\r\n",
            "CR-Only\r",
            "CR-Only\r",
            "CR/LF line\r\nMore data.\r\n",
            "CR/LF line\r\nMore data.\r\n"
        )

        // The buffer sizes are chosen such that the boundary conditions are
        // tested.
        val bufsizes = intArrayOf(7, 8, 6, 5, 7, 8, 11, 10)

        for (i in strings.indices) {
            reader = BufferedReader(
                BoundedReader(strings[i]!!),
                bufsizes[i]
            )
            while (reader.ready()) {
                val str: String? = reader.readLine()
                println("read>>$str")
            }
        }
    }


    private class BoundedReader(content: String) : Reader() {
        private val content: CharArray
        private val limit: Int = content.length
        private var pos = 0

        init {
            this.content = CharArray(limit)
            content.toCharArray(0, limit).copyInto(this.content)
        }

        override fun read(): Int {
            if (pos >= limit) throw RuntimeException("Hit infinite wait condition")
            return content[pos++].code
        }

        override fun read(buf: CharArray, off: Int, len: Int): Int {
            if (pos >= limit) throw RuntimeException("Hit infinite wait condition")
            val oldPos = pos
            val readlen = if (len > (limit - pos)) (limit - pos) else len
            for (i in off..<readlen) {
                buf[i] = read().toChar()
            }

            return (pos - oldPos)
        }

        override fun close() {}

        override fun ready(): Boolean {
            return pos < limit
        }
    }
}
