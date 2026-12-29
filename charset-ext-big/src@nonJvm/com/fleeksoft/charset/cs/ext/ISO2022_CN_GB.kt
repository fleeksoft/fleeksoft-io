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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK jdk.charsets/sun/nio/cs/ext/ISO2022_CN_GB.java.
// Changes recorded on 2024-10-18, 2024-10-19, 2024-10-22, 2024-11-20.

package com.fleeksoft.charset.cs.ext

import com.fleeksoft.charset.Charset
import com.fleeksoft.charset.CharsetDecoder
import com.fleeksoft.charset.CharsetEncoder
import com.fleeksoft.charset.cs.euc.EUC_CN


class ISO2022_CN_GB : ISO2022("x-ISO-2022-CN-GB") {
    override fun contains(cs: Charset): Boolean {
        // overlapping repertoire of EUC_CN, GB2312
        return ((cs is EUC_CN) || (cs.name() == "US-ASCII") || (cs is ISO2022_CN_GB))
    }

    override fun newDecoder(): CharsetDecoder {
        return ISO2022_CN.Decoder(this)
    }

    override fun newEncoder(): CharsetEncoder {
        return Encoder(this)
    }

    private class Encoder(cs: Charset) : ISO2022.Encoder(cs) {
        init {
            SODesig = SOD
            ISOEncoder = gb2312.newEncoder()
        }

        /*
         * Since ISO2022-CN-GB possesses a CharsetEncoder
         * without the corresponding CharsetDecoder half the
         * default replacement check needs to be overridden
         * since the parent class version attempts to
         * decode 0x3f (?).
         */
        override fun isLegalReplacement(repl: ByteArray): Boolean {
            // 0x3f is OK as the replacement byte
            return (repl.size == 1 && repl[0] == 0x3f.toByte())
        }

        companion object {
            private val gb2312: Charset = EUC_CN()

            private val SOD = byteArrayOf('$'.code.toByte(), ')'.code.toByte(), 'A'.code.toByte())
        }
    }
}
