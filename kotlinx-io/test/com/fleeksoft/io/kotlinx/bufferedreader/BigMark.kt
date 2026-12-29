/*
 * Copyright (c) 1997, 2010, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/BufferedReader/BigMark.java.
// Changes recorded on 2024-10-29, 2024-11-04, 2024-11-07, 2024-12-27, 2026-02-28, 2026-12-29.

package com.fleeksoft.io.kotlinx.bufferedreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.kotlinx.asInputStream
import com.fleeksoft.io.reader
import kotlinx.io.Buffer
import kotlinx.io.writeString
import kotlin.test.Test
import kotlin.test.assertEquals

class BigMarkTest {
    @Test
    fun main() {
        // A large read-ahead limit must not cause an immediate allocation of that size.
        val input = Buffer().apply { writeString("first\nsecond\n") }
        BufferedReader(input.asInputStream().reader(), 100).use { reader ->
            reader.mark(200)
            assertEquals("first", reader.readLine())
            reader.mark(Int.MAX_VALUE)
            assertEquals("second", reader.readLine())
        }
    }
}
