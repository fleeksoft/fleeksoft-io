// SPDX-License-Identifier: Apache-2.0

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

actual class NegativeArraySizeException: RuntimeException {
    actual constructor() : super()
    actual constructor(msg: String) : super(msg)
}
