/*
 * Copyright (c) 2001, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/InputStreamReader/One.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.inputstreamreader

import com.fleeksoft.io.ByteArrayInputStream
import com.fleeksoft.io.InputStreamReader

/* @test
   @bug 4401798
   @summary Check that single-character reads work properly
 */
class OneTest {
    @kotlin.test.Test
    fun testOne() {
        test("x")
        test("xy")
        test("xyz")
        test("\ud800\udc00")
        test("x\ud800\udc00")
    }

    private fun test(expect: String) {
        val `in`: ByteArray = expect.encodeToByteArray()

        object : Test(`in`, expect) {
            public override fun read() {
                while (true) {
                    val c: Int
                    if ((isr.read().also { c = it }) == -1) break
//                    sb.append(c.toChar())
                    sb += c.toChar()
                }
            }
        }

        object : Test(`in`, expect) {
            public override fun read() {
                while (true) {
                    val cb = CharArray(1)
                    if (isr.read(cb) == -1) break
//                    sb.append(cb[0])
                    sb += cb[0]
                }
            }
        }

        object : Test(`in`, expect) {
            public override fun read() {
                while (true) {
                    val cb = CharArray(2)
                    val n: Int
                    if ((isr.read(cb).also { n = it }) == -1) break
//                    sb.append(cb[0])
                    sb += cb[0]
//                    if (n == 2) sb.append(cb[1])
                    if (n == 2) sb += cb[1]
                }
            }
        }
    }

    private abstract class Test(`in`: ByteArray, var expect: String) {
        var isr: InputStreamReader = InputStreamReader(ByteArrayInputStream(`in`), "UTF-8")
        var sb: String = "" // FIXME: replace with StringBuffer

        init {
            go()
        }

        fun go() {
            read()
            if (expect != sb.toString()) throw Exception(
                ("Expected $expect, got $sb")
            )
        }

        abstract fun read()
    }
}
