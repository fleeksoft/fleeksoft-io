package com.fleeksoft.io

import com.fleeksoft.io.internal.ObjHelper

actual object ByteBufferFactory {
    actual fun wrap(byteArray: ByteArray, off: Int, len: Int): ByteBuffer {
        ObjHelper.checkFromIndexSize(off, len, byteArray.size)
        return HeapByteBuffer(
            byteArray = byteArray,
            mark = -1,
            position = off,
            limit = off + len,
            offset = 0
        )
    }

    actual fun allocate(capacity: Int): ByteBuffer {
        require(capacity >= 0) { "capacity must be >= 0" }
        return HeapByteBuffer(
            byteArray = ByteArray(capacity),
            mark = -1,
            position = 0,
            limit = capacity,
            offset = 0
        )
    }
}