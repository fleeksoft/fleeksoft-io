/*
 * Copyright (c) 2003, 2021, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK jdk.charsets/sun/nio/cs/ext/IBM949C.java.
// Changes recorded on 2024-10-18, 2024-10-19, 2024-10-22, 2024-11-20.

package com.fleeksoft.charset.cs.ext

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.CharsetEncoder
import com.fleeksoft.charset.cs.DoubleByte

class IBM949C : Charset("x-IBM949C", null) {
    

    override fun contains(cs: Charset): Boolean {
        return ((cs.name() == "US-ASCII")
                || (cs is IBM949C))
    }

    override fun newDecoder(): CharsetDecoder {
        return DoubleByte.Decoder(
            this,
            IBM949.DecodeHolder.b2c,
            Holder.b2cSB,
            0xa1,
            0xfe
        )
    }

    override fun newEncoder(): CharsetEncoder {
        return DoubleByte.Encoder(this, Holder.c2b, Holder.c2bIndex)
    }

    private object Holder {
        val b2cSB: CharArray = CharArray(0x100)
        val c2b: CharArray
        val c2bIndex: CharArray

        init {
            for (i in 0..0x7f) {
                b2cSB[i] = i.toChar()
            }
            for (i in 0x80..0xff) {
                b2cSB[i] = IBM949.DecodeHolder.b2cSB[i]
            }

            c2b = IBM949.EncodeHolder.c2b.copyOf()
            c2bIndex = IBM949.EncodeHolder.c2bIndex.copyOf()
            var c = '\u0000'
            while (c < '\u0080') {
                val index = c2bIndex[c.code shr 8].code
                c2b[index + (c.code and 0xff)] = c
                ++c
            }
        }
    }
}
