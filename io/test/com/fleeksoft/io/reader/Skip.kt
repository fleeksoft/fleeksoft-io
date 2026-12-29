/*
 * Copyright (c) 1998, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/Reader/Skip.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.reader

import com.fleeksoft.io.CharArrayReader
import com.fleeksoft.io.Reader
import com.fleeksoft.io.StringReader
import kotlin.test.Test
import kotlin.test.assertEquals

class SkipTest {

    val readersArray: Array<Array<Reader>>
        get() = arrayOf(
//            arrayOf(LineNumberReader(FileReader(Skip.Companion.file))),
            arrayOf(CharArrayReader(charArrayOf(27.toChar()))),
//            arrayOf(PushbackReader(FileReader(Skip.Companion.file))),
//            arrayOf(FileReader(Skip.Companion.file)),
            arrayOf(StringReader(byteArrayOf(42.toByte()).decodeToString()))
        )

    @Test
    fun testEof() {
        readersArray.forEach { readers ->
            readers.forEach { reader ->
                eof(reader)
            }
        }
    }

    fun eof(r: Reader) {
        r.skip(Long.MAX_VALUE)
        assertEquals(r.skip(1), 0)
        assertEquals(r.read(), -1)
    }


    val skipNoIAEs: Array<Array<Reader>>
        get() = arrayOf(
            arrayOf(CharArrayReader(charArrayOf(27.toChar()))),
            arrayOf(StringReader(byteArrayOf(42.toByte()).decodeToString()))
        )

    @Test
    fun testNoIAE() {
        skipNoIAEs.forEach { readers ->
            readers.forEach { reader ->
                testNoIAEInternal(reader)
            }
        }
    }

    fun testNoIAEInternal(r: Reader) {
        r.skip(-1)
    }
}
