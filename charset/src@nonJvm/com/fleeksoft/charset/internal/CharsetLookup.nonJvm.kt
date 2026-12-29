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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/nio/charset/Charset.java.
// Changes recorded on 2024-10-23, 2024-11-20, 2026-12-29.

@file:OptIn(InternalCharsetApi::class)

package com.fleeksoft.charset.internal

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.Charsets
import com.fleeksoft.charset.annotation.InternalCharsetApi
import com.fleeksoft.charset.spi.CharsetProviderRegistry
import kotlin.concurrent.Volatile

internal actual object CharsetLookup {
    private val standardProvider = StandardCharsetsProvider()

    // As in Charset.lookup, match and return from a single, safely published snapshot.
    private class Entry(val name: String, val charset: Charset)

    @Volatile private var cache1: Entry? = null
    @Volatile private var cache2: Entry? = null

    actual fun forName(charsetName: String): Charset {
        return lookup(Charsets.normalizeCharsetName(charsetName)) ?: throw Exception("Unknown charset: $charsetName")
    }

    actual fun isSupported(charsetName: String): Boolean = lookup(Charsets.normalizeCharsetName(charsetName)) != null

    private fun cache(charsetName: String, cs: Charset) {
        cache2 = cache1
        cache1 = Entry(charsetName, cs)
    }

    private fun lookup(charsetName: String): Charset? {
        val entry = cache1
        if (entry != null && entry.name == charsetName) return entry.charset
        // We expect most programs to use one Charset repeatedly.
        // We convey a hint to this effect to the VM by putting the
        // level 1 cache miss code in a separate method.
        return lookup2(charsetName)
    }

    private fun lookup2(charsetName: String): Charset? {
        val entry = cache2
        if (entry != null && entry.name == charsetName) {
            cache2 = cache1
            cache1 = entry
            return entry.charset
        }
        var cs: Charset? = null
        val stdKey = CharsetNameMapping.standardCharsetMapKeys[charsetName]
        if (stdKey != null && (standardProvider.charsetForName(stdKey).also { cs = it }) != null) {
            cache(charsetName, cs!!)
            return cs
        }

        val extKey = CharsetNameMapping.extendedCharsetMapKeys[charsetName]
        if (extKey != null) {
            CharsetProviderRegistry.providers.forEach { provider ->
                if ((provider.factory.charsetForName(extKey).also { cs = it }) != null) {
                    cache(charsetName, cs!!)
                    return cs
                }
            }
        }

        return null
    }
}