/*
 * Copyright (c) 2020, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/Reader/ReadIntoZeroLengthArray.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.reader

import com.fleeksoft.io.CharArrayReader
import com.fleeksoft.io.Reader
import com.fleeksoft.io.StringReader
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/*
 * @test
 * @bug 8248383
 * @summary Ensure that zero is returned for read into zero length array
 * @run testng ReadIntoZeroLengthArray
 */
class ReadIntoZeroLengthArrayTest {
//    private var file: File? = null

    private var cbuf0: CharArray = CharArray(0)
    private var cbuf1: CharArray = CharArray(1)

    @BeforeTest
    fun setup() {
//        file = File.createTempFile("foo", "bar", File("."))
        cbuf0 = CharArray(0)
        cbuf1 = CharArray(1)
    }

    @AfterTest
    fun teardown() {
//        file.delete()
    }

    @Test
    fun main() {
        readersArray.forEach { readers ->
            readers.forEach { reader ->
                test0(reader)
            }
        }
        readersArray.forEach { readers ->
            readers.forEach { reader ->
                test1(reader)
            }
        }
    }

    val readersArray: Array<Array<Reader>>
        get() {
//            val fileReader: Reader = FileReader(file)
            return arrayOf(
                arrayOf(CharArrayReader(charArrayOf(27.toChar()))),
//                arrayOf(PushbackReader(fileReader)),
//                arrayOf(fileReader),
                arrayOf(StringReader(byteArrayOf(42.toByte()).decodeToString()))
            )
        }

    fun test0(r: Reader) {
        assertEquals(r.read(cbuf0), 0)
    }

    fun test1(r: Reader) {
        assertEquals(r.read(cbuf1, 0, 0), 0)
    }
}
