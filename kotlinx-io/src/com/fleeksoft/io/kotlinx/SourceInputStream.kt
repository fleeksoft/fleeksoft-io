/*
 * Copyright 2017-2023 JetBrains s.r.o. and respective authors and developers.
 * Copyright (C) 2014 Square, Inc.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

// Adapted by Fleek Soft from kotlinx-io (SourcesJvm.kt).
// Changes recorded on 2024-10-24, 2024-11-04.

package com.fleeksoft.io.kotlinx

import com.fleeksoft.io.InputStream
import kotlinx.io.InternalIoApi
import kotlinx.io.Source
import kotlinx.io.readByteArray

@OptIn(InternalIoApi::class)
internal class SourceInputStream(private val source: Source) : InputStream() {
    private var sourceMark: Source? = null

    private fun source(): Source = sourceMark ?: source

    override fun mark(readLimit: Int) {
        sourceMark = source().peek()
    }

    override fun markSupported(): Boolean {
        return true
    }

    override fun reset() {
        sourceMark?.close()
        sourceMark = null
    }

    override fun read(): Int {
        if (source().exhausted()) {
            return -1
        }
        return source().readByte().toInt() and 0xff
    }

    override fun read(bytes: ByteArray, off: Int, len: Int): Int {
        return source().readAtMostTo(bytes, off, off + len)
    }

    override fun readAllBytes(): ByteArray {
        return source().readByteArray()
    }

    override fun available(): Int {
        return minOf(source().buffer.size.toInt(), Int.MAX_VALUE - 1)
    }

    fun exhausted(): Boolean {
        return source().exhausted()
    }

    override fun close() {
        return source().close()
    }
}