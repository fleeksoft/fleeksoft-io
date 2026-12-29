/*
 * Copyright (c) 2006, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK jdk.charsets/sun/nio/cs/ext/IBM834.java.
// Changes recorded on 2024-10-18, 2024-10-22, 2024-11-20.

package com.fleeksoft.charset.cs.ext

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.CharsetEncoder
import com.fleeksoft.charset.cs.CharsetMapping
import com.fleeksoft.charset.cs.DoubleByte

// EBCDIC DBCS-only Korean
open class IBM834 : Charset("x-IBM834", null) {
    override fun contains(cs: Charset): Boolean {
        return (cs is IBM834)
    }

    override fun newDecoder(): CharsetDecoder {
        return DoubleByte.Decoder_DBCSONLY(
            this, IBM933.DecodeHolder.b2c, null, 0x40, 0xfe
        ) // hardcode the b2min/max
    }

    override fun newEncoder(): CharsetEncoder {
        return Encoder(this)
    }

    protected class Encoder(cs: Charset) : DoubleByte.Encoder_DBCSONLY(
        cs, byteArrayOf(0xfe.toByte(), 0xfe.toByte()),
        IBM933.EncodeHolder.c2b, IBM933.EncodeHolder.c2bIndex, false
    ) {
        override fun encodeChar(ch: Char): Int {
            val bb = super.encodeChar(ch)
            if (bb == CharsetMapping.UNMAPPABLE_ENCODING) {
                // Cp834 has 6 additional non-roundtrip char->bytes
                // mappings, see#6379808
                if (ch == '\u00b7') {
                    return 0x4143
                } else if (ch == '\u00ad') {
                    return 0x4148
                } else if (ch == '\u2015') {
                    return 0x4149
                } else if (ch == '\u223c') {
                    return 0x42a1
                } else if (ch == '\uff5e') {
                    return 0x4954
                } else if (ch == '\u2299') {
                    return 0x496f
                }
            }
            return bb
        }

        override fun isLegalReplacement(repl: ByteArray): Boolean {
            if (repl.size == 2 && repl[0] == 0xfe.toByte() && repl[1] == 0xfe.toByte()) return true
            return super.isLegalReplacement(repl)
        }
    }
}
