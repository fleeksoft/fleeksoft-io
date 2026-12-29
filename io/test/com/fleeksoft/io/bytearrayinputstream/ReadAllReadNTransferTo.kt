/*
 * Copyright (c) 2018, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK test/jdk/java/io/ByteArrayInputStream/ReadAllReadNTransferTo.java.
// Changes recorded on 2024-10-29.

package com.fleeksoft.io.bytearrayinputstream

import com.fleeksoft.io.ByteArrayInputStream
import kotlin.random.Random

/* @test
 * @library /test/lib
 * @build jdk.test.lib.RandomFactory
 * @run main ReadAllReadNTransferTo
 * @bug 6766844 8180451
 * @summary Verify ByteArrayInputStream readAllBytes, readNBytes, and transferTo
 * @key randomness
 */
object ReadAllReadNTransferTo {
    private const val SIZE = 0x4d4d

    private val random: Random = Random

    fun main(vararg args: String?) {
        val buf = ByteArray(SIZE)
        random.nextBytes(buf)
        val position: Int = random.nextInt(SIZE / 2)
        val size: Int = random.nextInt(SIZE - position)

        var bais: ByteArrayInputStream = ByteArrayInputStream(buf)
        bais.readAllBytes()
        if (bais.read(ByteArray(0)) != -1) {
            throw RuntimeException("read(byte[]) did not return -1")
        }
        if (bais.read(ByteArray(1), 0, 0) != -1) {
            throw RuntimeException("read(byte[],int,int) did not return -1")
        }

        bais = ByteArrayInputStream(buf, position, size)
        val off = if (size < 2) 0 else random.nextInt(size / 2)
        val len = if (size - off < 1) 0 else random.nextInt(size - off)

        val bN = ByteArray(off + len)
        if (bais.readNBytes(bN, off, len) != len) {
            throw RuntimeException("readNBytes return value")
        }
        if (!bN.copyOfRange(off, off + len).contentEquals(buf.copyOfRange(position, position + len))) {
            throw RuntimeException("readNBytes content")
        }

        val bAll: ByteArray = bais.readAllBytes()
        requireNotNull(bAll) { "readAllBytes return value" }
        if (bAll.size != size - len) {
            throw RuntimeException("readAllBytes return value length")
        }
        val rangeToCompare = buf.copyOfRange(position + len, position + len + bAll.size)

        if (!bAll.contentEquals(rangeToCompare)) {
            throw RuntimeException("readAllBytes content")
        }

        bais = ByteArrayInputStream(buf)
        /*val baos: ByteArrayOutputStream = ByteArrayOutputStream(buf.size)
        if (bais.transferTo(baos) !== buf.size) {
            throw RuntimeException("transferTo return value length")
        }
        if (!Arrays.equals(buf, baos.toByteArray())) {
            throw RuntimeException("transferTo content")
        }*/
    }
}
