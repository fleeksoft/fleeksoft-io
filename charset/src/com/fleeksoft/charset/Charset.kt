/*
 * Copyright (c) 2000, 2023, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/nio/charset/Charset.java.
// Changes recorded on 2024-10-18, 2024-10-22, 2024-10-23, 2024-10-30, 2024-11-20, 2024-12-17.

package com.fleeksoft.charset

import com.fleeksoft.io.ByteBuffer
import com.fleeksoft.io.CharBuffer

expect abstract class Charset : Comparable<Charset> {

    fun name(): String

    abstract fun newDecoder(): CharsetDecoder
    abstract fun newEncoder(): CharsetEncoder

    abstract fun contains(cs: Charset): Boolean

    fun decode(bb: ByteBuffer): CharBuffer

    fun encode(cb: CharBuffer): ByteBuffer

    fun encode(str: String): ByteBuffer

    open fun canEncode(): Boolean

    final override fun compareTo(other: Charset): Int

    final override fun equals(other: Any?): Boolean

    final override fun toString(): String

    final override fun hashCode(): Int
}