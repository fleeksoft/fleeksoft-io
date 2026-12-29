/*
 * Copyright (c) 2015, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/Reader/ReaderBulkReadContract.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.reader

import com.fleeksoft.io.*
import kotlin.test.Test

/*
 * @test
 * @bug 8029689
 * @summary checks the bounds part of the contract of java.io.Reader.read(char[], int, int):
 *
 *              0 <= off <= off+len <= cbuf.length
 *
 *          for publicly exported subtypes of java.io.Reader
 */
class ReaderBulkReadContractTest {

    @Test
    fun main() {
        val t = ReaderBulkReadContractTest()
        t.test()
    }

    private fun test() {
        val args: Iterator<Array<Any>> = args()
        while (args.hasNext()) {
            val a: Array<Any> = args.next()
            val r: Reader = a[0] as Reader
            val size = a[1] as Int
            val off = a[2] as Int
            val len = a[3] as Int
            try {
                read(r, size, off, len)
            } finally {
                r.close()
            }
        }
    }

    private fun args(): Iterator<Array<Any>> {
        val lens: Array<Int> = arrayOf<Int>(Int.MIN_VALUE, -5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5, Int.MAX_VALUE)
        val offs: Array<Int> = arrayOf<Int>(Int.MIN_VALUE, -5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5, Int.MAX_VALUE)
        val sizes: Array<Int> = arrayOf<Int>(0, 1, 2, 3, 4, 5)
        val contents = arrayOf<String>("", "a", "ab")

        val fs: List<(String) -> Reader> = listOf(
            { s: String -> BufferedReader(StringReader(s)) },
            { s: String -> CharArrayReader(s.toCharArray()) },
            { s: String -> InputStreamReader(ByteArrayInputStream(s.encodeToByteArray())) },
            { s: String -> PushbackReader(StringReader(s)) },
            { s: String -> StringReader(s) }
        )

        // The easiest way to produce a cartesian product from a small fixed number of sets
        val tuples: MutableList<Array<Any>> = mutableListOf()
        for (len in lens) for (off in offs) for (s in contents) for (size in sizes) for (f in fs) tuples.add(
            arrayOf(
                f.invoke(s),
                size,
                off,
                len
            )
        )

        return tuples.iterator()
    }


    private fun read(r: Reader, size: Int, off: Int, len: Int) {
        var ex: IndexOutOfBoundsException? = null
        try {
            r.read(CharArray(size), off, len)
        } catch (e: IndexOutOfBoundsException) {
            ex = e
        }

        val incorrectBounds = off < 0 || len < 0 || len > size - off
        val exceptionThrown = ex != null

        if (incorrectBounds != exceptionThrown) { // incorrectBounds iff exceptionThrown
            throw AssertionError("r=$r, size=$size, off=$off, len=$len, incorrectBounds=$incorrectBounds, exceptionThrown=$exceptionThrown")
        }
    }
}
