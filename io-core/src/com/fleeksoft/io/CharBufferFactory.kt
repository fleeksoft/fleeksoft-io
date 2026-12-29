package com.fleeksoft.io

expect object CharBufferFactory {
    fun wrap(charArray: CharArray, off: Int = 0, len: Int = charArray.size - off): CharBuffer

    /** As in java.nio.CharBuffer.wrap(CharSequence, start, end), [len] is the exclusive end index. */
    fun wrap(charSequence: CharSequence, off: Int = 0, len: Int = charSequence.length): CharBuffer
    fun allocate(capacity: Int): CharBuffer
}