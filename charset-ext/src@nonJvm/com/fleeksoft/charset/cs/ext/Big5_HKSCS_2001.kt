/*
 * Copyright (c) 2002, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK jdk.charsets/sun/nio/cs/ext/Big5_HKSCS_2001.java.
// Changes recorded on 2024-10-18, 2024-10-22, 2024-11-20.

package com.fleeksoft.charset.cs.ext

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.CharsetEncoder
import com.fleeksoft.charset.cs.DoubleByte
import com.fleeksoft.charset.cs.HKSCS

class Big5_HKSCS_2001 : Charset("x-Big5-HKSCS-2001", null) {
    override fun contains(cs: Charset): Boolean {
        return ((cs.name() == "US-ASCII")
                || (cs is Big5)
                || (cs is Big5_HKSCS_2001))
    }

    override fun newDecoder(): CharsetDecoder {
        return Decoder(this)
    }

    override fun newEncoder(): CharsetEncoder {
        return Encoder(this)
    }

    private class Decoder(cs: Charset) : HKSCS.Decoder(cs, big5, b2cBmp, b2cSupp) {
        companion object {
            private val big5 = Big5().newDecoder() as DoubleByte.Decoder

            private val b2cBmp = arrayOfNulls<CharArray>(0x100)
            private val b2cSupp = arrayOfNulls<CharArray>(0x100)

            init {
                initb2c(
                    b2cBmp,
                    HKSCS2001Mapping.b2cBmpStr
                )
                initb2c(
                    b2cSupp,
                    HKSCS2001Mapping.b2cSuppStr
                )
            }
        }
    }

    private class Encoder(cs: Charset) : HKSCS.Encoder(cs, big5, c2bBmp, c2bSupp) {
        companion object {
            private val big5 = Big5().newEncoder() as DoubleByte.Encoder

            val c2bBmp: Array<CharArray?> = arrayOfNulls<CharArray>(0x100)
            val c2bSupp: Array<CharArray?> = arrayOfNulls<CharArray>(0x100)

            init {
                initc2b(
                    c2bBmp, HKSCS2001Mapping.b2cBmpStr,
                    HKSCS2001Mapping.pua
                )
                initc2b(c2bSupp, HKSCS2001Mapping.b2cSuppStr, null)
            }
        }
    }
}
