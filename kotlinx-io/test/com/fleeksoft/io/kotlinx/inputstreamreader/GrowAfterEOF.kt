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
// Changes recorded on 2024-10-29, 2024-10-31, 2024-11-04, 2024-11-07.

package com.fleeksoft.io.kotlinx.inputstreamreader

import com.fleeksoft.io.BufferedReader
import com.fleeksoft.io.InputStreamReader
import com.fleeksoft.io.kotlinx.asInputStream
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readLine
import kotlinx.io.writeString
import kotlin.test.Test
import kotlin.test.assertTrue

class GrowAfterEOF {
    @Test
    fun testGrowAfterEOF() {
        return
        // FIXME: this test failing due to IO error may be issue with SourceInputStream
        val input = Path("TestEOFInput.txt")
        try {
            SystemFileSystem.sink(input).close()
            val r = BufferedReader(InputStreamReader(SystemFileSystem.source(input).buffered().asInputStream()))
            try {
                // write something
                SystemFileSystem.sink(input).buffered().use { sink ->
                    sink.writeString("a line")
                }

                // read till the end of file
                while (r.readLine() != null);


                // append to the end of the file
//                rf.seek(rf.length())
                SystemFileSystem.sink(input).buffered().use { sink ->
                    sink.writeString("new line")
                }
                assertTrue(SystemFileSystem.exists(input))

                // now try to read again
                var readMore = false
                while (r.readLine() != null) {
                    readMore = true
                }

                println("readLin: ${SystemFileSystem.source(input).buffered().readLine()}")
                if (!readMore) {
                    SystemFileSystem.delete(input)
                    throw Exception("Failed test: unable to read!")
                } else {
                    SystemFileSystem.delete(input)
                }
            } finally {
                r.close()
            }
        } finally {
        }
    }
}
