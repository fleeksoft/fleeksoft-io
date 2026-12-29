/*
 * Copyright (C) 2014 Square, Inc.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

// Adapted by Fleek Soft from Okio (JvmOkio.kt).
// Changes recorded on 2024-11-06, 2026-12-29.

package com.fleeksoft.io.okio

import com.fleeksoft.io.Constants
import com.fleeksoft.io.InputStream
import okio.Buffer
import okio.Source
import okio.Timeout

internal open class OkioInputStreamSource(
    private val input: InputStream
) : Source {
    private val buffer = ByteArray(Constants.DEFAULT_BYTE_BUFFER_SIZE)

    override fun read(sink: Buffer, byteCount: Long): Long {
        if (byteCount == 0L) return 0L
        require(byteCount >= 0L) { "byteCount < 0: $byteCount" }
        val size = minOf(byteCount, buffer.size.toLong()).toInt()
        val read = input.read(buffer, 0, size)
        if (read == -1) return -1L
        sink.write(buffer, 0, read)
        return read.toLong()
    }

    override fun timeout(): Timeout = Timeout.NONE

    override fun close() = input.close()

    override fun toString() = "source($input)"
}