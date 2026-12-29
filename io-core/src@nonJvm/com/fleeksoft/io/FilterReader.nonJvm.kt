/*
 * Copyright (c) 1996, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/io/FilterReader.java.
// Changes recorded on 2024-10-29.

package com.fleeksoft.io

actual abstract class FilterReader actual constructor(private val reader: Reader) : Reader() {
    actual override fun read(): Int {
        return reader.read()
    }

    actual override fun read(cbuf: CharArray, off: Int, len: Int): Int {
        return reader.read(cbuf, off, len)
    }

    actual override fun skip(n: Long): Long {
        return reader.skip(n)
    }

    actual override fun ready(): Boolean {
        return reader.ready()
    }

    actual override fun markSupported(): Boolean {
        return reader.markSupported()
    }

    actual override fun reset() {
        reader.reset()
    }

    actual override fun close() {
        reader.close()
    }
}