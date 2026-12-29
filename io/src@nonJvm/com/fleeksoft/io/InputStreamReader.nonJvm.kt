/*
 * Copyright (c) 1996, 2023, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/io/InputStreamReader.java.
// Changes recorded on 2024-10-24, 2024-10-29.

package com.fleeksoft.io

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.Charsets

actual open class InputStreamReader : Reader {

    private val sd: StreamDecoder

    actual constructor(inputStream: InputStream) : this(inputStream, Charsets.UTF8)
    actual constructor(inputStream: InputStream, charsetName: String) : this(inputStream, Charsets.forName(charsetName))
    actual constructor(inputStream: InputStream, charset: Charset) {
        sd = StreamDecoder(inputStream, charset)
    }
    actual constructor(inputStream: InputStream, dec: CharsetDecoder) {
        sd = StreamDecoder(inputStream, dec)
    }

    /**
     * Returns the name of the character encoding being used by this stream.
     *
     *
     *  If the encoding has an historical name then that name is returned;
     * otherwise the encoding's canonical name is returned.
     *
     *
     *  If this instance was created with the [ ][.InputStreamReader] constructor then the returned
     * name, being unique for the encoding, may differ from the name passed to
     * the constructor. This method will return `null` if the
     * stream has been closed.
     *
     * @return The historical name of this encoding, or
     * `null` if the stream has been closed
     *
     * @see Charset
     */
    fun getEncoding(): String? {
        return sd.getEncoding()
    }

    /**
     * Reads a single character.
     *
     * @return The character read, or -1 if the end of the stream has been
     *         reached
     *
     * @throws com.fleeksoft.io.exception.IOException If an I/O error occurs
     */
    override fun read(): Int {
        return sd.read()
    }

    actual override fun read(cbuf: CharArray, off: Int, len: Int): Int {
        return sd.read(cbuf, off, len)
    }

    override fun read(cbuf: CharArray): Int {
        return sd.read(cbuf)
    }

    override fun ready(): Boolean {
        return sd.ready()
    }

    actual override fun close() {
        sd.close()
    }
}