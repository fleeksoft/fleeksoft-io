/*
 * Copyright (c) 2005, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK jdk.charsets/sun/nio/cs/ext/MSISO2022JP.java.
// Changes recorded on 2024-10-18, 2024-11-20.

package com.fleeksoft.charset.cs.ext

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.CharsetEncoder
import com.fleeksoft.charset.cs.DoubleByte

class MSISO2022JP : ISO2022_JP("x-windows-iso2022jp") {

    override fun contains(cs: Charset): Boolean {
        return super.contains(cs) || (cs is MSISO2022JP)
    }

    override fun newDecoder(): CharsetDecoder {
        return Decoder(this, CoderHolder.DEC0208, null)
    }

    override fun newEncoder(): CharsetEncoder {
        return Encoder(this, CoderHolder.ENC0208, null, true)
    }

    private object CoderHolder {
        val DEC0208: DoubleByte.Decoder = JIS_X_0208_MS932().newDecoder() as DoubleByte.Decoder
        val ENC0208: DoubleByte.Encoder = JIS_X_0208_MS932().newEncoder() as DoubleByte.Encoder
    }
}
