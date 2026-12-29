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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/CharArrayReader/OverflowInSkip.java.
// Changes recorded on 2024-10-29, 2026-12-29.

package com.fleeksoft.io.chararrayreader

import com.fleeksoft.io.CharArrayReader
import kotlin.test.Test

class OverflowInSkipTest {
    @Test
    fun main() {
        val a = "_123456789_123456789_123456789_123456789"
            .toCharArray() // a.length > 33
        CharArrayReader(a).use { car ->
            val small: Long = 33
            val big = Long.MAX_VALUE

            val smallSkip: Long = car.skip(small)
            if (smallSkip != small) throw Exception(
                ("Expected to skip " + small
                        + " chars, but skipped " + smallSkip)
            )

            val expSkip = a.size - small
            val bigSkip: Long = car.skip(big)
            if (bigSkip != expSkip) throw Exception(
                ("Expected to skip " + expSkip
                        + " chars, but skipped " + bigSkip)
            )
        }
    }
}
