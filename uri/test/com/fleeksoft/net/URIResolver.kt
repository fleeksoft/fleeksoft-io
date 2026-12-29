/*
The MIT License

Copyright (c) 2009-2024 Jonathan Hedley <https://jsoup.org/>

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/

// Adapted by Fleek Soft from jsoup (StringUtil.java).
// Changes recorded on 2024-11-20.

package com.fleeksoft.net

import com.fleeksoft.io.exception.URISyntaxException

object URIResolver {
    private val validUriScheme = Regex("^[a-zA-Z][a-zA-Z0-9+-.]*:")
    private val extraDotSegmentsRegex = Regex("""^/(?:\.\.?/)+""")

    fun resolve(base: URI, relUrl: String): URI {
        // Strip control characters from relUrl
        var sanitizedRelUrl = stripControlChars(relUrl)

        // Fix relUrl if it starts with "?"
        if (sanitizedRelUrl.startsWith("?")) {
            sanitizedRelUrl = base.getPath() + sanitizedRelUrl
        }

        // Resolve the relative URI against the base URI
        val resolvedUri = base.resolve(sanitizedRelUrl)

        val path = resolvedUri.getPath() ?: return resolvedUri
        val fixedPath = when {
            // Android 7 can omit the slash after the authority when the base has no path.
            path.isNotEmpty() && !path.startsWith('/') && resolvedUri.getRawAuthority() != null -> "/$path"
            else -> extraDotSegmentsRegex.replaceFirst(path, "/")
        }
        if (fixedPath == path) return resolvedUri

        // Build the final URI with the fixed path
        return URI(
            resolvedUri.getScheme(),
            resolvedUri.getAuthority(),
            fixedPath,
            resolvedUri.getQuery(),
            resolvedUri.getFragment()
        )
    }

    fun resolve(baseUrl: String, relUrl: String): String {
        // Normalize URLs by stripping control characters
        val sanitizedBaseUrl = stripControlChars(baseUrl)
        val sanitizedRelUrl = stripControlChars(relUrl)
        if (sanitizedRelUrl.isEmpty()) return baseUrl

        return try {
            val base = try {
                URI(sanitizedBaseUrl)
            } catch (e: URISyntaxException) {
                // If the base is invalid, check if relUrl is absolute on its own
                val abs = URI(sanitizedRelUrl)
                if (abs.isAbsolute()) return abs.toString()
                throw e // If relUrl is not absolute, rethrow the exception
            }

            // Keep the URI's escaped form, including %20 in paths.
            resolve(base, sanitizedRelUrl).toString()
        } catch (e: URISyntaxException) {
            // Check if relUrl has a valid scheme as a fallback
            if (validUriScheme.containsMatchIn(sanitizedRelUrl)) sanitizedRelUrl else ""
        } catch (e: IllegalArgumentException) {
            // Check if relUrl has a valid scheme as a fallback
            if (validUriScheme.containsMatchIn(sanitizedRelUrl)) sanitizedRelUrl else ""
        }
    }

    private fun stripControlChars(input: String): String {
        return input.filter { it.code >= 32 }
    }
}
