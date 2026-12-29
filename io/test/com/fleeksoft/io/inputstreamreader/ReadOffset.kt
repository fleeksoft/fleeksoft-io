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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/InputStreamReader/ReadOffset.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.inputstreamreader

import com.fleeksoft.charset.Charsets
import com.fleeksoft.charset.toByteArray
import com.fleeksoft.io.ByteArrayInputStream
import com.fleeksoft.io.InputStream
import com.fleeksoft.io.InputStreamReader
import kotlin.test.Test

/* @test
 * @bug 4399447
 * @summary Ensure that read offsets work properly
 */
class ReadOffsetTest {
    @Test
    fun testReadOffset() {
        val `is`: InputStream = ByteArrayInputStream("foo bar".toByteArray(Charsets.forName("US-ASCII")))
        val isr = InputStreamReader(`is`, "US-ASCII")
        val cbuf = CharArray(100)
        val n: Int
        println(isr.read(cbuf, 0, 3).also { n = it })
        println(isr.read(cbuf, n, cbuf.size - n))
    }
}
