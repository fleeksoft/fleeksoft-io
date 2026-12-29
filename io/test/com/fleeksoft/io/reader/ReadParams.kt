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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/Reader/ReadParams.java.
// Changes recorded on 2024-10-29, 2024-11-14, 2026-12-29.

package com.fleeksoft.io.reader

import com.fleeksoft.io.*
import kotlin.test.Test
import kotlin.test.assertFailsWith

/*
 * @test
 * @bug 4127657
 * @summary Check for correct handling of parameters to
 *          XXXXReader.read(b, off, len).
 *
 */
class ReadParamsTest {
    private val values = intArrayOf(
        Int.MIN_VALUE, -1, 0, 1, 4, 16, 31,
        32, 33, Int.MAX_VALUE
    )

    @Test
    fun main() {
        val sr = StringReader(ByteArray(512).decodeToString())
        test(sr)

        test(BufferedReader(sr))

        test(CharArrayReader(CharArray(8)))

        val ir = InputStreamReader(ByteArrayInputStream(ByteArray(512)))
        test(ir)

        test(PushbackReader(sr, 2))

//        val pw = PipedWriter()
//        val pir = PipedReader(pw)
//        pw.write(CharArray(512), 0, 512)
//        test(pir)
    }

    private fun test(rdr: Reader) {
        // A null assertion here would fail in the caller, before Reader.read executes.
        val buf = CharArray(32)
        for (off in values) {
            for (len in values) {
                if (off !in 0..buf.size || len < 0 || len > buf.size - off) {
                    assertFailsWith<IndexOutOfBoundsException>("reader=$rdr, off=$off, len=$len") {
                        rdr.read(buf, off, len)
                    }
                } else {
                    rdr.read(buf, off, len)
                }
            }
        }
    }
}
