/*
 * Copyright (c) 1994, 2024, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/lang/String.java.
// Changes recorded on 2024-10-18, 2024-11-20.

package com.fleeksoft.charset.internal

// todo: jdk @IntrinsicCandidate methods replaces with hand-written assembly and/ or hand-written compiler IR -- a compiler intrinsic -- to improve performance
object JLA {
    fun decodeASCII(sa: ByteArray, sp: Int, da: CharArray, dp: Int, len: Int): Int {
        var count = StringCoding.countPositives(sa, sp, len)
        while (count < len) {
            if (sa[sp + count] < 0) {
                break
            }
            count++
        }
        StringLatin1.inflate(sa, sp, da, dp, count)
        return count
    }

    fun encodeASCII(sa: CharArray, sp: Int, da: ByteArray, dp: Int, len: Int): Int {
        var i = 0
        var currentSp = sp
        var currentDp = dp

        while (i < len) {
            val c = sa[currentSp++]
            if (c >= '\u0080') break
            da[currentDp++] = c.code.toByte()
            i++
        }
        return i
    }

    fun inflateBytesToChars(src: ByteArray, srcOff: Int, dst: CharArray, dstOff: Int, len: Int) {
        StringLatin1.inflate(src, srcOff, dst, dstOff, len)
    }

}


/*
 * Copyright (c) 2000, 2022, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/lang/StringCoding.java.
// Changes recorded on 2024-10-18, 2024-11-20.

internal object StringCoding {
    fun countPositives(ba: ByteArray, off: Int, len: Int): Int {
        val limit = off + len
        for (i in off until limit) {
            if (ba[i] < 0) {
                return i - off
            }
        }
        return len
    }
}


/*
 * Copyright (c) 2015, 2024, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/lang/StringLatin1.java.
// Changes recorded on 2024-10-18, 2024-11-20.

internal object StringLatin1 {
    // TODO: @IntrinsicCandidate
    fun inflate(src: ByteArray, srcOff: Int, dst: CharArray, dstOff: Int, len: Int) {
        var currentSrcOff = srcOff
        var currentDstOff = dstOff
        for (i in 0 until len) {
            dst[currentDstOff++] = (src[currentSrcOff++].toInt() and 0xff).toChar()
        }
    }
}