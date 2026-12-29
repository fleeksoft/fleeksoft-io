/*
 * Copyright (c) 2000, 2024, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/nio/HeapCharBuffer.java.
// Changes recorded on 2024-10-22, 2024-10-29, 2026-12-29.

package com.fleeksoft.io

import com.fleeksoft.io.exception.BufferOverflowException
import com.fleeksoft.io.exception.BufferUnderflowException
import com.fleeksoft.io.internal.assert

internal class HeapCharBuffer(
    charArray: CharArray,
    position: Int,
    offset: Int,
    limit: Int,
    mark: Int = -1,
    cap: Int = charArray.size,
    readOnly: Boolean = false
) : CharBuffer(
    charArray = charArray,
    position = position,
    offset = offset,
    limit = limit,
    mark = mark,
    cap = cap,
    readOnly = readOnly,
) {
    override fun isReadOnly(): Boolean = readOnly

    override fun slice(): CharBuffer = slice(position(), remaining())

    override fun slice(index: Int, length: Int): CharBuffer {
        checkFromIndexSize(index, length, limit())
        return HeapCharBuffer(
            charArray,
            position = 0,
            limit = length,
            cap = length,
            offset = ix(index),
            readOnly = readOnly
        )
    }

    override fun duplicate(): CharBuffer {
        return HeapCharBuffer(
            charArray = charArray,
            position = bufferPosition,
            offset = bufferOffset,
            limit = bufferLimit,
            mark = bufferMark,
            cap = capacity(),
            readOnly = readOnly,
        )
    }

    override fun asReadOnlyBuffer(): CharBuffer {
        return HeapCharBuffer(
            charArray = charArray,
            position = bufferPosition,
            offset = bufferOffset,
            limit = bufferLimit,
            mark = bufferMark,
            cap = capacity(),
            readOnly = true,
        )
    }

    private fun ix(i: Int): Int {
        return i + bufferOffset
    }

    override fun get(): Char = charArray[ix(nextGetIndex())]

    override fun get(index: Int): Char = charArray[ix(checkIndex(index))]

    override fun get(dstCharArray: CharArray, off: Int, len: Int): CharBuffer {
        checkFromIndexSize(off, len, dstCharArray.size)
        val pos = position()
        if (len > limit() - pos) {
            throw BufferUnderflowException()
        }
        val p = ix(pos)
        charArray.copyInto(dstCharArray, destinationOffset = off, startIndex = p, endIndex = p + len)
        position(pos + len)
        return this
    }

    override fun get(index: Int, dstCharArray: CharArray, off: Int, len: Int): CharBuffer {
        checkFromIndexSize(index, len, limit())
        checkFromIndexSize(off, len, dstCharArray.size)
        val i = ix(index)
        charArray.copyInto(
            destination = dstCharArray,
            destinationOffset = off,
            startIndex = i,
            endIndex = i + len
        )
        return this
    }

    override fun put(c: Char): CharBuffer {
        ensureWritable()
        charArray[ix(nextPutIndex())] = c
        return this
    }

    override fun put(index: Int, c: Char): CharBuffer {
        ensureWritable()
        charArray[ix(checkIndex(index))] = c
        return this
    }

    override fun put(src: CharArray, off: Int, len: Int): CharBuffer {
        ensureWritable()
        checkFromIndexSize(off, len, src.size)
        val pos = position()
        if (len > limit() - pos) {
            throw BufferOverflowException()
        }
        src.copyInto(charArray, ix(pos), off, off + len)
        position(pos + len)
        return this
    }

    override fun put(index: Int, src: CharArray, off: Int, len: Int): CharBuffer {
        ensureWritable()
        checkFromIndexSize(index, len, limit())
        checkFromIndexSize(off, len, src.size)
        src.copyInto(charArray, ix(index), off, off + len)
        return this
    }


    // HeapCharBufferR rejects writes even before checking the source and range.
    override fun put(src: CharBuffer): CharBuffer {
        ensureWritable()
        return super.put(src)
    }

    override fun put(index: Int, src: CharBuffer, off: Int, len: Int): CharBuffer {
        ensureWritable()
        return super.put(index, src, off, len)
    }

    override fun put(src: String, start: Int, end: Int): CharBuffer {
        ensureWritable()
        val length = end - start
        checkFromIndexSize(start, length, src.length)
        val pos = position()
        val lim = limit()
        val rem = if (pos <= lim) lim - pos else 0
        if (length > rem) throw BufferOverflowException()
        src.toCharArray(charArray, ix(pos), start, end)
        position(pos + length)
        return this
    }

    override fun compact(): CharBuffer {
        ensureWritable()
        val pos = position()
        val lim = limit()
        assert(pos <= lim)
        val rem = if (pos <= lim) lim - pos else 0
        val p = ix(pos)
        charArray.copyInto(charArray, ix(0), p, p + rem)
        position(rem)
        limit(capacity())
        discardMark()
        return this
    }

    override fun toString(start: Int, end: Int): String {
        return charArray.concatToString(ix(start), ix(end))
    }

}
