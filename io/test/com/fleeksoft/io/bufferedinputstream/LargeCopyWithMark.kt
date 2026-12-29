/*
 * Copyright (c) 2013, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedInputStream/LargeCopyWithMark.java.
// Changes recorded on 2024-10-29.

package com.fleeksoft.io.bufferedinputstream

/*class LargeCopyWithMark {
    val BUFF_SIZE: Int = 8192
    val BIS_BUFF_SIZE: Int = Int.MAX_VALUE / 2 + 100
    val BYTES_TO_COPY: Long = 2L * Int.MAX_VALUE

    init {
        val cond: Boolean = BIS_BUFF_SIZE * 2 < 0
        require(!cond) { "doubling must overflow" }
    }

    @Test
    @Test fun main() {
        val buff = ByteArray(BUFF_SIZE)

        MyInputStream(BYTES_TO_COPY).use { myis ->
            BufferedInputStream(myis, BIS_BUFF_SIZE).use { bis ->
                MyOutputStream().use { myos ->

                    // will require a buffer bigger than BIS_BUFF_SIZE
                    bis.mark(BIS_BUFF_SIZE + 100)
                    while (true) {
                        val count: Int = bis.read(buff, 0, BUFF_SIZE)
                        if (count == -1) break
                        myos.write(buff, 0, count)
                    }
                }
            }
        }
    }
}

private class MyInputStream(private var bytesLeft: Long) : InputStream() {
    override fun read(): Int {
        return 0
    }

    @Override
    
    fun read(b: ByteArray): Int {
        return read(b, 0, b.size)
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (bytesLeft <= 0) return -1
        val result: Long = Math.min(bytesLeft, len.toLong())
        bytesLeft -= result
        return result.toInt()
    }

    @Override
    
    fun available(): Int {
        return if (bytesLeft > 0) 1 else 0
    }
}

private class MyOutputStream : OutputStream() {
    @Override
    
    fun write(b: Int) {
    }

    @Override
    
    fun write(b: ByteArray?) {
    }

    @Override
    
    fun write(b: ByteArray?, off: Int, len: Int) {
    }
}*/
