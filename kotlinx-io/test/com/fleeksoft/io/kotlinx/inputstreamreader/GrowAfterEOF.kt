/*
 * Copyright (c) 1998, 2010, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/InputStreamReader/GrowAfterEOF.java.
// Changes recorded on 2024-10-29, 2024-10-31, 2024-11-04, 2024-11-07, 2026-12-29.

package com.fleeksoft.io.kotlinx.inputstreamreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.InputStreamReader
import com.fleeksoft.io.kotlinx.asInputStream
import kotlinx.io.Buffer
import kotlinx.io.writeString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GrowAfterEOFTest {
    @Test
    fun testGrowAfterEOF() {
        // Append data after EOF without reopening the reader or requiring a filesystem.
        val source = Buffer()
        BufferedReader(InputStreamReader(source.asInputStream())).use { reader ->
            source.writeString("a line")
            assertEquals("a line", reader.readLine())
            assertNull(reader.readLine())
            source.writeString("new line")
            assertEquals("new line", reader.readLine())
            assertNull(reader.readLine())
        }
    }
}
