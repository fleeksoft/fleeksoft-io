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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK jdk.charsets/sun/nio/cs/ext/MS50220.java.
// Changes recorded on 2024-10-18, 2024-10-19, 2024-11-20.

package com.fleeksoft.charset.cs.ext

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.CharsetEncoder
import com.fleeksoft.charset.cs.DoubleByte
import com.fleeksoft.charset.cs.jis.JIS_X_0212

open class MS50220 : ISO2022_JP {
    constructor() : super("x-windows-50220")

    protected constructor(canonicalName: String) : super(canonicalName)

    override fun contains(cs: Charset): Boolean {
        return super.contains(cs) ||
                (cs is JIS_X_0212) ||
                (cs is MS50220)
    }

    override fun newDecoder(): CharsetDecoder {
        return Decoder(this, Holder.DEC0208, Holder.DEC0212)
    }

    override fun newEncoder(): CharsetEncoder {
        return Encoder(this, Holder.ENC0208, Holder.ENC0212, doSBKANA())
    }

    private object Holder {
        val DEC0208 = JIS_X_0208_MS5022X().newDecoder() as DoubleByte.Decoder

        val DEC0212 = JIS_X_0212_MS5022X().newDecoder() as DoubleByte.Decoder

        val ENC0208 = JIS_X_0208_MS5022X().newEncoder() as DoubleByte.Encoder

        val ENC0212 = JIS_X_0212_MS5022X().newEncoder() as DoubleByte.Encoder
    }

    override fun doSBKANA(): Boolean {
        return false
    }
}
