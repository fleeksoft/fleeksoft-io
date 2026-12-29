/*
 * Copyright 2010-2018 JetBrains s.r.o. and Kotlin Programming Language contributors.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

// Adapted by Fleek Soft from the Kotlin standard library (IOStreams.kt).
// Changes recorded on 2024-10-24, 2024-10-29, 2026-02-04.

@file:OptIn(ExperimentalContracts::class)

package com.fleeksoft.io

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.Charsets
import com.fleeksoft.charset.toByteArray
import kotlin.contracts.ExperimentalContracts

public inline fun String.byteInputStream(charset: Charset = Charsets.UTF8): ByteArrayInputStream =
    ByteArrayInputStream(toByteArray(charset))

public inline fun InputStream.reader(charset: Charset = Charsets.UTF8): InputStreamReader =
    InputStreamReader(this, charset)

public inline fun InputStream.bufferedReader(charset: Charset = Charsets.UTF8): BufferedReader =
    reader(charset).buffered()