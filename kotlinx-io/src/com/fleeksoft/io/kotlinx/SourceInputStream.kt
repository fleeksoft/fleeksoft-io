/*
 * Copyright 2017-2023 JetBrains s.r.o. and respective authors and developers.
 * Copyright (C) 2014 Square, Inc.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

// Adapted by Fleek Soft from kotlinx-io (SourcesJvm.kt).
// Changes recorded on 2024-10-24, 2024-11-04, 2026-12-29.

package com.fleeksoft.io.kotlinx

import com.fleeksoft.io.BufferedInputStream
import com.fleeksoft.io.InputStream
import kotlinx.io.InternalIoApi
import kotlinx.io.Source
import kotlinx.io.readByteArray

@OptIn(InternalIoApi::class)
internal class SourceInputStream(source: Source) : InputStream() {
    // Keep reads on the source itself until a mark requires replaying data.
    private var input: InputStream = object : InputStream() {
        override fun read(): Int = if (source.exhausted()) -1 else source.readByte().toInt() and 0xff

        override fun read(bytes: ByteArray, off: Int, len: Int): Int {
            if (off < 0 || len < 0 || off > bytes.size - len) throw IndexOutOfBoundsException()
            if (len == 0) return 0
            return source.readAtMostTo(bytes, off, off + len)
        }

        override fun readAllBytes(): ByteArray = source.readByteArray()
        override fun available(): Int = minOf(source.buffer.size, Int.MAX_VALUE.toLong()).toInt()
        override fun close() = source.close()
    }

    override fun mark(readLimit: Int) {
        if (!input.markSupported()) input = BufferedInputStream(input)
        input.mark(readLimit)
    }

    override fun markSupported(): Boolean = true
    override fun reset() = input.reset()
    override fun read(): Int = input.read()
    override fun read(bytes: ByteArray, off: Int, len: Int): Int = input.read(bytes, off, len)
    override fun readAllBytes(): ByteArray = input.readAllBytes()
    override fun available(): Int = input.available()
    override fun skip(n: Long): Long = input.skip(n)
    override fun close() = input.close()
}
