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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/nio/Buffer.java.
// Changes recorded on 2024-10-22, 2024-10-23, 2024-10-29, 2024-11-14, 2026-12-29.

package com.fleeksoft.io

import com.fleeksoft.io.exception.BufferOverflowException
import com.fleeksoft.io.exception.BufferUnderflowException
import com.fleeksoft.io.exception.ReadOnlyBufferException
import com.fleeksoft.io.internal.ObjHelper

actual abstract class Buffer(
    protected var bufferPosition: Int = 0,
    protected var bufferLimit: Int,
    val cap: Int,
    protected var bufferMark: Int = -1
) {

    init {
        require(bufferLimit in 0..cap && bufferPosition in 0..bufferLimit)
        if (bufferMark >= 0 && bufferMark > bufferPosition) {
            throw IllegalArgumentException("mark > position: ($bufferMark > $bufferPosition)")
        }
    }

    actual fun remaining(): Int {
        val rem = bufferLimit - bufferPosition
        return if (rem > 0) rem else 0
    }

    actual fun capacity(): Int = cap
    actual fun limit(): Int = bufferLimit
    open fun limit(newLimit: Int): Buffer {
        if (newLimit > cap || newLimit < 0) {
            throw IllegalArgumentException("Invalid newLimit: $newLimit")
        }
        bufferLimit = newLimit
        if (bufferPosition > newLimit) bufferPosition = newLimit
        if (bufferMark > newLimit) bufferMark = -1
        return this
    }

    actual abstract fun isReadOnly(): Boolean

    actual fun position(): Int = bufferPosition
    open fun position(pos: Int): Buffer {
        require(pos in 0..bufferLimit) { "Invalid position: $pos" }
        if (bufferMark > pos) bufferMark = -1
        bufferPosition = pos
        return this
    }

    open fun flip(): Buffer {
        bufferLimit = bufferPosition
        bufferPosition = 0
        bufferMark = -1
        return this
    }

    open fun clear(): Buffer {
        bufferPosition = 0
        bufferLimit = cap
        bufferMark = -1
        return this
    }

    actual fun hasRemaining(): Boolean = bufferPosition < bufferLimit
    open fun mark(): Buffer {
        bufferMark = bufferPosition
        return this
    }

    fun discardMark() {
        bufferMark = -1
    }

    open fun reset(): Buffer {
        val m = bufferMark
        require(bufferMark >= 0) { "mark < 0" }
        bufferPosition = m
        return this
    }

    open fun rewind(): Buffer {
        bufferPosition = 0
        bufferMark = -1
        return this
    }

    actual abstract fun arrayOffset(): Int
    actual abstract fun array(): Any
    actual abstract fun hasArray(): Boolean
    abstract fun slice(): Buffer
    abstract fun slice(index: Int, length: Int): Buffer
    abstract fun duplicate(): Buffer

    protected fun ensureWritable() {
        if (isReadOnly()) throw ReadOnlyBufferException()
    }

    protected fun nextPutIndex(): Int {
        val p = bufferPosition
        if (p >= bufferLimit) throw BufferOverflowException()
        bufferPosition = p + 1
        return p
    }

    protected fun nextGetIndex(): Int {
        val p = bufferPosition
        if (p >= bufferLimit) throw BufferUnderflowException()
        bufferPosition = p + 1
        return p
    }

    protected fun checkIndex(index: Int): Int {
        if (index < 0 || index >= bufferLimit) throw IndexOutOfBoundsException("Invalid index: $index")
        return index
    }

    protected fun checkIndex(index: Int, nb: Int): Int {
        val length = bufferLimit - nb + 1
        if (index < 0 || index >= length)
            throw IndexOutOfBoundsException()

        return index
    }


    protected fun checkFromIndexSize(fromIndex: Int, size: Int, destSize: Int): Int {
        ObjHelper.checkFromIndexSize(fromIndex, size, destSize)
        return fromIndex
    }

    protected fun checkFromToIndex(fromIndex: Int, toIndex: Int, length: Int): Int {
        if (fromIndex < 0 || fromIndex > toIndex || toIndex > length)
            throw IndexOutOfBoundsException()
        return fromIndex
    }
}

actual fun Buffer.setPositionExt(pos: Int): Buffer {
    return this.position(pos)
}

actual fun Buffer.setLimitExt(newLimit: Int): Buffer {
    return this.limit(newLimit)
}

actual fun Buffer.clearExt(): Buffer {
    return this.clear()
}

actual fun Buffer.flipExt(): Buffer {
    return this.flip()
}

actual fun Buffer.rewindExt(): Buffer {
    return this.rewind()
}

actual fun Buffer.markExt(): Buffer {
    return this.mark()
}

actual fun Buffer.resetExt(): Buffer {
    return this.reset()
}

actual fun Buffer.sliceExt(): Buffer {
    return this.slice()
}

actual fun Buffer.sliceExt(index: Int, length: Int): Buffer {
    return this.slice(index, length)
}