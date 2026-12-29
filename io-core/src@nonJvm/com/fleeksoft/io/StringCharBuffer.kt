/*
 * Copyright (c) 2000, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/nio/StringCharBuffer.java.
// Changes recorded on 2026-12-29.

package com.fleeksoft.io

import com.fleeksoft.io.exception.ReadOnlyBufferException

/** Read-only view of a CharSequence. A mutable sequence can change underneath the view. */
internal class StringCharBuffer(
    private val sequence: CharSequence,
    position: Int,
    limit: Int,
    offset: Int = 0,
    capacity: Int = sequence.length,
    mark: Int = -1
) : CharBuffer(null, position, offset, limit, mark, capacity, readOnly = true) {
    override fun isReadOnly(): Boolean = true

    override fun slice(): CharBuffer = slice(position(), remaining())

    override fun slice(index: Int, length: Int): CharBuffer {
        checkFromIndexSize(index, length, limit())
        return StringCharBuffer(sequence, 0, length, bufferOffset + index, length)
    }

    override fun duplicate(): CharBuffer =
        StringCharBuffer(sequence, position(), limit(), bufferOffset, capacity(), bufferMark)

    override fun asReadOnlyBuffer(): CharBuffer = duplicate()

    override fun get(): Char = sequence[bufferOffset + nextGetIndex()]
    override fun get(index: Int): Char = sequence[bufferOffset + checkIndex(index)]
    override fun put(c: Char): CharBuffer = throw ReadOnlyBufferException()
    override fun put(index: Int, c: Char): CharBuffer = throw ReadOnlyBufferException()
    override fun compact(): CharBuffer = throw ReadOnlyBufferException()

    override fun toString(start: Int, end: Int): String =
        sequence.subSequence(bufferOffset + start, bufferOffset + end).toString()
}
