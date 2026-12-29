/*
 * Copyright (c) 1994, 2023, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/io/InputStream.java.
// Changes recorded on 2024-10-24, 2024-10-25, 2024-10-29, 2025-02-14.

package com.fleeksoft.io

import com.fleeksoft.io.exception.EOFException
import com.fleeksoft.io.exception.IOException
import com.fleeksoft.io.exception.OutOfMemoryError
import com.fleeksoft.io.internal.MathHelper
import com.fleeksoft.io.internal.ObjHelper

actual abstract class InputStream actual constructor() : Closeable {

    actual abstract fun read(): Int

    actual open fun read(bytes: ByteArray, off: Int, len: Int): Int {
        ObjHelper.checkFromIndexSize(off, len, bytes.size)
        if (len == 0) {
            return 0
        }

        var c = read()
        if (c == -1) {
            return -1
        }
        bytes[off] = c.toByte()

        var i = 1
        try {
            for (j in 1 until len) {
                c = read()
                if (c == -1) {
                    break
                }
                bytes[off + j] = c.toByte()
                i++
            }
        } catch (ee: IOException) {
            // Handling the exception
        }
        return i
    }

    actual open fun read(bytes: ByteArray): Int {
        return read(bytes, 0, bytes.size)
    }

    actual open fun readNBytes(len: Int): ByteArray {
        require(len >= 0) { "len < 0" }

        var bufs: MutableList<ByteArray>? = null
        var result: ByteArray? = null
        var total = 0
        var remaining = len
        var n: Int

        do {
            var buf = ByteArray(minOf(remaining, Constants.IS_DEFAULT_BYTE_BUFFER_SIZE))
            var nread = 0

            // Read to EOF which may read more or less than buffer size
            while (read(buf, nread, minOf(buf.size - nread, remaining)).also { n = it } > 0) {
                nread += n
                remaining -= n
            }

            if (nread > 0) {
                if (Constants.MAX_BUFFER_SIZE - total < nread) {
                    throw OutOfMemoryError("Required array size too large")
                }
                if (nread < buf.size) {
                    buf = buf.copyOfRange(0, nread)
                }
                total += nread
                if (result == null) {
                    result = buf
                } else {
                    if (bufs == null) {
                        bufs = ArrayList()
                        bufs.add(result)
                    }
                    bufs.add(buf)
                }
            }
            // If the last call to read returned -1 or the number of bytes
            // requested have been read then break
        } while (n >= 0 && remaining > 0)

        if (bufs == null) {
            return if (result == null) {
                ByteArray(0)
            } else if (result.size == total) {
                result
            } else {
                result.copyOf(total)
            }
        }

        result = ByteArray(total)
        var offset = 0
        remaining = total
        for (b in bufs) {
            val count = minOf(b.size, remaining)
            b.copyInto(result, destinationOffset = offset, startIndex = 0, endIndex = count)
            offset += count
            remaining -= count
        }

        return result
    }

    actual open fun readNBytes(bytes: ByteArray, off: Int, len: Int): Int {
        ObjHelper.checkFromIndexSize(off, len, bytes.size)
        var n = 0
        while (n < len) {
            val count = read(bytes, off + n, len - n)
            if (count < 0) break
            n += count
        }
        return n
    }

    actual open fun readAllBytes(): ByteArray {
        return readNBytes(Int.MAX_VALUE)
    }

    actual open fun mark(readLimit: Int) {
    }

    actual open fun markSupported(): Boolean = false

    actual open fun reset() {
        throw IOException("mark/reset not supported")
    }

    actual open fun skip(n: Long): Long {
        var remaining = n
        var nr: Int

        if (n <= 0) {
            return 0
        }

        val size = minOf(Constants.IS_MAX_SKIP_BUFFER_SIZE, remaining)
        val skipBuffer = ByteArray(size.toInt())
        while (remaining > 0) {
            nr = read(skipBuffer, 0, minOf(size, remaining).toInt())
            if (nr < 0) {
                break
            }
            remaining -= nr.toLong()
        }

        return n - remaining
    }

    actual open fun skipNBytes(n: Long) {
        var n = n
        while (n > 0) {
            val ns = skip(n)
            if (ns in 1..n) {
                n -= ns
            } else if (ns == 0L) { // no bytes skipped
                if (read() == -1) {
                    throw EOFException()
                }
                n--
            } else { // skipped negative or too many bytes
                throw IOException("Unable to skip exactly")
            }
        }
    }

    actual override fun close() {
    }

    actual open fun available(): Int {
        return 0
    }

    actual open fun transferTo(out: OutputStream): Long {
        requireNotNull(out) { "out" }
        var transferred = 0L
        val buffer = ByteArray(Constants.IS_DEFAULT_BYTE_BUFFER_SIZE)
        var read: Int
        while (this.read(buffer, 0, Constants.IS_DEFAULT_BYTE_BUFFER_SIZE).also { read = it } >= 0) {
            out.write(buffer, 0, read)
            if (transferred < Long.MAX_VALUE) {
                transferred = try {
                    MathHelper.addExact(transferred, read.toLong())
                } catch (ignore: ArithmeticException) {
                    Long.MAX_VALUE
                }
            }
        }
        return transferred
    }

}