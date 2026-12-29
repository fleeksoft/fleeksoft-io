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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedReader/SkipNegative.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.bufferedreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.CharArrayReader
import kotlin.test.Test

/* @test
   @bug 4152453
   @summary Skip must throw an exception for negative args
*/
class SkipNegativeTest {

    @Test
    fun main() {
        val cbuf: CharArray = "testString".toCharArray()
        val CAR = CharArrayReader(cbuf)
        val BR = BufferedReader(CAR)
        val nchars = -1L
        try {
            val actual: Long = BR.skip(nchars)
        } catch (e: IllegalArgumentException) {
            // Negative argument caught
            return
        }
        throw Exception("Skip should not accept negative values")
    }
}
