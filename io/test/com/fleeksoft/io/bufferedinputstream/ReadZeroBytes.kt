/*
 * Copyright (c) 2004, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedInputStream/ReadZeroBytes.java.
// Changes recorded on 2024-10-29, 2026-12-29.

import com.fleeksoft.io.BufferedInputStream
import com.fleeksoft.io.InputStream
import kotlin.test.Test

/**
 * This class tests to see if BufferedInputStream of zero length array
 * invokes the read method or not. Invoking read could block which is
 * incompatible behavior for zero length array.
 */
class ReadZeroBytesTest {
    @Test
    fun main() {
        val `in` = BufferedInputStream(ThrowingInputStream())
        `in`.read(ByteArray(0), 0, 0)
    }
}

internal class ThrowingInputStream : InputStream() {
    override fun read(): Int {
        return 0
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        throw RuntimeException("Read invoked for len == 0")
    }
}
