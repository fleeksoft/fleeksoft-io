/*
 * Copyright (C) 2014 Square, Inc.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

// Adapted by Fleek Soft from Okio (TestUtil.kt).
// Changes recorded on 2024-11-06.

package com.fleeksoft.io.okio

import com.fleeksoft.charset.Charsets
import com.fleeksoft.charset.decodeToString
import kotlin.jvm.JvmStatic
import kotlin.test.assertEquals

object TestUtil {
    @JvmStatic
    fun assertByteArrayEquals(expectedUtf8: String, b: ByteArray) {
        assertEquals(expectedUtf8, b.decodeToString(Charsets.UTF8))
    }
}