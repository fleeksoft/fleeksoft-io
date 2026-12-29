/*
 * Copyright (c) 2022, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/InputStreamReader/StatefulDecoderNearEOF.java.
// Changes recorded on 2024-10-29, 2024-10-31, 2026-12-29.

package com.fleeksoft.io.inputstreamreader

import com.fleeksoft.charset.Charsets
import com.fleeksoft.charset.CodingErrorActionValue
import com.fleeksoft.charset.Platform
import com.fleeksoft.charset.isJvmOrAndroid
import com.fleeksoft.io.ByteArrayInputStream
import com.fleeksoft.io.InputStreamReader
import com.fleeksoft.io.exception.IOException
import com.fleeksoft.io.exception.MalformedInputException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StatefulDecoderNearEOFTest {
    @Test
    fun testStateFulDecoderNearEOF() {
        inputs().forEach {
            testStatefulDecoderNearEOF(it[0] as ByteArray, it[1] as Int)
        }
    }

    fun inputs(): Array<Array<Any>> {
        return arrayOf(
            // BOM, followed by High surrogate (in UTF-16LE).
            // First read() should throw an exception.
            arrayOf(
                byteArrayOf(0xff.toByte(), 0xfe.toByte(), 0, 0xd8.toByte()),
                0
            ),  // BOM, followed by 'A', 'B', 'C', then by High surrogate (in UTF-16LE).
            // Fourth read() should throw an exception.

            arrayOf(byteArrayOf(0xff.toByte(), 0xfe.toByte(), 0x41.toByte(), 0, 0x42.toByte(), 0, 0x43.toByte(), 0, 0, 0xd8.toByte()), 3),
        )
    }

    fun testStatefulDecoderNearEOF(ba: ByteArray, numSucessReads: Int) {
        if (Platform.isJvmOrAndroid()) {
            // FIXME: allow this from jdk21
            return
        }
        InputStreamReader(
            ByteArrayInputStream(ba),
            Charsets.forName("UTF-16").newDecoder().onMalformedInput(CodingErrorActionValue.REPORT)
        ).use { r ->
            // Issue read() as many as numSucessReads which should not fail
            (1..numSucessReads).forEach { i ->
                try {
                    assertEquals(r.read(), ba[i * 2].toInt())
                } catch (e: IOException) {
                    throw Exception(e)
                }
            }

            // Final dangling high surrogate should throw an exception
            assertFailsWith<MalformedInputException> {
                r.read()
            }
        }
    }
}
