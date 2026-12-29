/*
 * Copyright (c) 2016, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/CharArrayReader/OverflowInRead.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.chararrayreader

import com.fleeksoft.io.CharArrayReader
import kotlin.test.Test

class OverflowInReadTest {
    @Test
    fun main() {
        val a = "_123456789_123456789_123456789_123456789".toCharArray() // a.length > 33
        CharArrayReader(a).use { car ->
            val len1 = 33
            val buf1 = CharArray(len1)
            if (car.read(buf1, 0, len1) != len1) throw Exception("Expected to read $len1 chars")

            val len2: Int = 500
            val buf2 = CharArray(len2)
            val expLen2 = a.size - len1
            if (car.read(buf2, 0, len2) != expLen2) throw Exception("Expected to read $expLen2 chars")
        }
    }
}
