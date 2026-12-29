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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/jdk/internal/util/ArraysSupport.java.
// Changes recorded on 2024-10-18, 2024-11-20, 2025-02-14.

package com.fleeksoft.io.internal

object ArraysSupport {
    const val SOFT_MAX_ARRAY_LENGTH = Int.MAX_VALUE - 8

    fun newLength(oldLength: Int, minGrowth: Int, prefGrowth: Int): Int {
        // Preconditions not checked because of inlining
        // require(oldLength >= 0) { "Old length must be >= 0" }
        // require(minGrowth > 0) { "Minimum growth must be > 0" }

        val prefLength = oldLength + maxOf(minGrowth, prefGrowth) // might overflow
        return if (prefLength in 1..SOFT_MAX_ARRAY_LENGTH) {
            prefLength
        } else {
            // Call a separate method for huge length calculation
            hugeLength(oldLength, minGrowth)
        }
    }

    private fun hugeLength(oldLength: Int, minGrowth: Int): Int {
        val minLength = oldLength + minGrowth
        if (minLength < 0) { // overflow
            throw Exception("Required array length $oldLength + $minGrowth is too large")
        }
        return when {
            minLength <= SOFT_MAX_ARRAY_LENGTH -> SOFT_MAX_ARRAY_LENGTH
            else -> minLength
        }
    }
}