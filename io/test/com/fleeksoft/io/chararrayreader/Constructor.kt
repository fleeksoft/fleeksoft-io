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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/CharArrayReader/Constructor.java.
// Changes recorded on 2024-10-29, 2024-11-14.

package com.fleeksoft.io.chararrayreader

import com.fleeksoft.io.CharArrayReader
import kotlin.test.Test

class Constructor {
    @Test
    fun main() {
        val values: IntArray = intArrayOf(
            Int.MIN_VALUE, -1, 0, 1, 4, 16, 31,
            32, 33, Int.MAX_VALUE
        )
        val b: Array<CharArray?> = arrayOf<CharArray?>(null, CharArray(32))

        var i = 0
        var j = 0
        var k = 0
        var nullPtr = false
        var indexOutBnd = false

        i = 0
        while (i < b.size) {
            j = 0
            while (j < values!!.size) {
                k = 0
                while (k < values.size) {
                    nullPtr = (b[i] == null)

                    val bufLen = if (nullPtr) 0 else b[i]!!.size
                    indexOutBnd = (values[j] < 0)
                            || (values[j] > bufLen)
                            || (values[k] < 0)
                            || ((values[j] + values[k]) < 0)

                    try {
                        val rdr = CharArrayReader(b[i]!!, values[j], values[k])
                    } catch (e: NullPointerException) {
                        if (!nullPtr) {
                            throw Exception("should not throw NullPointerException")
                        }
                        k++
                        continue
                    } catch (e: IllegalArgumentException) {
                        if (!indexOutBnd) {
                            throw Exception("should not throw IllegalArgumentException")
                        }
                        k++
                        continue
                    }

                    if (nullPtr || indexOutBnd) {
                        throw Exception("Failed to detect illegal argument")
                    }
                    k++
                }
                j++
            }
            i++
        }
    }
}
