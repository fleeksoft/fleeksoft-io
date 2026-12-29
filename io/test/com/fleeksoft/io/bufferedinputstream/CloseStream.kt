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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedInputStream/CloseStream.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.bufferedinputstream

import com.fleeksoft.io.BufferedInputStream
import com.fleeksoft.io.InputStream
import com.fleeksoft.io.exception.IOException
import kotlin.test.Test

class CloseStreamTest {

    @Test
    fun main() {
        val input = BufferedInputStream(MyInputStream())

        input.read()
        input.close()

        try {
            input.read() // IOException should be thrown here
            throw RuntimeException("No exception during read on closed stream")
        } catch (e: IOException) {
            ("Test passed: IOException is thrown")
        }
    }
}

private class MyInputStream : InputStream() {
    override fun close() {
        if (status == OPEN) {
            status = CLOSED
        } else throw IOException()
    }

    override fun read(): Int {
        if (status == CLOSED) throw IOException()
        return 'a'.code.toByte().toInt()
    }

    private val OPEN = 1
    private val CLOSED = 2
    private var status = OPEN
}
