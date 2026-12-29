/*
 * Copyright (c) 2000, 2023, Oracle and/or its affiliates. All rights reserved.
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

// Adapted by Fleek Soft for Kotlin Multiplatform from OpenJDK java.base/java/net/URI.java.
// Changes recorded on 2024-11-14.

package com.fleeksoft.net

expect class URI : Comparable<URI> {
    constructor(str: String)
    constructor(scheme: String?, userInfo: String?, host: String?, port: Int, path: String?, query: String?, fragment: String?)
    constructor(scheme: String?, authority: String?, path: String?, query: String?, fragment: String?)
    constructor(scheme: String?, host: String?, path: String?, fragment: String?)
    constructor(scheme: String?, ssp: String?, fragment: String?)

    fun parseServerAuthority(): URI
    fun normalize(): URI
    fun resolve(uri: URI): URI
    fun resolve(str: String): URI
    fun relativize(uri: URI): URI
    fun isAbsolute(): Boolean
    fun isOpaque(): Boolean
    fun getRawSchemeSpecificPart(): String?
    fun getSchemeSpecificPart(): String?
    fun getAuthority(): String?
    fun getRawAuthority(): String?
    fun getUserInfo(): String?
    fun getRawUserInfo(): String?
    fun getPath(): String?
    fun getRawPath(): String?
    fun getQuery(): String?
    fun getRawQuery(): String?
    fun getFragment(): String?
    fun getRawFragment(): String?
    fun getScheme(): String?
    fun getHost(): String?
    fun getPort(): Int

    override fun compareTo(that: URI): Int
}