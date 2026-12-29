package com.fleeksoft.io

import com.fleeksoft.io.internal.ObjHelper

actual object CharBufferFactory {
    actual fun wrap(charArray: CharArray, off: Int, len: Int): CharBuffer {
        ObjHelper.checkFromIndexSize(off, len, charArray.size)
        return HeapCharBuffer(charArray = charArray, position = off, offset = 0, limit = off + len)
    }

    actual fun wrap(charSequence: CharSequence, off: Int, len: Int): CharBuffer {
        if (off < 0 || len < off || len > charSequence.length) throw IndexOutOfBoundsException()
        return StringCharBuffer(charSequence, off, len)
    }

    actual fun allocate(capacity: Int): CharBuffer {
        require(capacity >= 0) { "capacity must be >= 0" }
        return HeapCharBuffer(charArray = CharArray(capacity), position = 0, offset = 0, limit = capacity)
    }
}

fun test() {

}