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

// This OpenJDK notice applies to the URISyntaxException implementation.
// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/net/URISyntaxException.java.
// Changes recorded on 2024-10-29, 2024-11-14, 2024-12-17, 2026-02-11.

package com.fleeksoft.io.exception

actual open class IOException : Exception {
    actual constructor() : super()
    actual constructor(msg: String) : super(msg)
}

actual open class EOFException : IOException {
    actual constructor() : super()
    actual constructor(msg: String) : super(msg)
}

actual abstract class VirtualMachineError : Error {
    constructor() : super()
    constructor(msg: String) : super(msg)
}

actual class OutOfMemoryError : VirtualMachineError {
    actual constructor() : super()
    actual constructor(msg: String) : super(msg)
}

actual class ArrayIndexOutOfBoundsException : IndexOutOfBoundsException {
    actual constructor() : super()
    actual constructor(msg: String) : super(msg)
}

actual class ReadOnlyBufferException actual constructor() : UnsupportedOperationException()
actual open class CharacterCodingException actual constructor() : IOException()
actual class BufferUnderflowException actual constructor() : RuntimeException()
actual class BufferOverflowException actual constructor() : RuntimeException()
actual class MalformedInputException actual constructor(inputLength: Int) : CharacterCodingException() {
    override val message: String? = "Input length = $inputLength"
}

actual class UnmappableCharacterException actual constructor(inputLength: Int) : Exception() {
    override val message: String? = "Input length = $inputLength"
}

actual class CoderMalfunctionError actual constructor(cause: Exception) : Error(cause)

actual class UncheckedIOException : RuntimeException {
    actual constructor(message: String, cause: IOException) : super(message, cause)
    actual constructor(cause: IOException) : super(cause)

    actual override val cause: IOException?
        get() = super.cause as IOException?
}


actual class URISyntaxException : Exception {
    private var _input: String = ""
    private var _index: Int = -1
    private var _reason: String

    actual constructor(input: String, reason: String, index: Int) : super(reason) {
        if (index < -1) {
            throw IllegalArgumentException()
        } else {
            this._input = input
            this._index = index
        }
        this._reason = reason
    }

    actual fun getInput(): String = _input
    actual fun getIndex(): Int = _index

    actual constructor(input: String, reason: String) : this(input, reason, -1)

    actual fun getReason(): String {
        return _reason
    }

    override val message: String?
        get() {
            val sb = StringBuilder()
            sb.append(_reason)
            if (this._index > -1) {
                sb.append(" at index ")
                sb.append(this._index)
            }

            sb.append(": ")
            sb.append(this._input)
            return sb.toString()
        }
}


actual class NegativeArraySizeException: RuntimeException {
    actual constructor() : super()
    actual constructor(msg: String) : super(msg)
}