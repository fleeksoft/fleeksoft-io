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

// Adapted by Fleek Soft from jsoup (StringUtilTest.java).
// Changes recorded on 2024-11-20.

package com.fleeksoft.net

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UrlResolveTest {
    @Test
    fun resolvesRelativeUrls() {
        assertEquals("http://example.com/g", URIResolver.resolve("http://example.com/b/c/d;p?q", "../../../../g"))
        assertEquals("", URIResolver.resolve("wrong", "also wrong"))
        assertEquals("https://example.com/one", URIResolver.resolve("https://example.com/one", ""))
        assertEquals("http://example.com/one/two?three", URIResolver.resolve("http://example.com", "./one/two?three"))
        assertEquals("http://example.com/one/two?three", URIResolver.resolve("http://example.com?one", "./one/two?three"))
        assertEquals("http://example.com/one/two?three#four", URIResolver.resolve("http://example.com", "./one/two?three#four"))
        assertEquals("https://example.com/one", URIResolver.resolve("http://example.com/", "https://example.com/one"))
        assertEquals("http://example.com/one/two.html", URIResolver.resolve("http://example.com/two/", "../one/two.html"))
        assertEquals("https://example2.com/one", URIResolver.resolve("https://example.com/", "//example2.com/one"))
        assertEquals("https://example.com:8080/one", URIResolver.resolve("https://example.com:8080", "./one"))
        assertEquals("https://example2.com/one", URIResolver.resolve("http://example.com/", "https://example2.com/one"))
        assertEquals("https://example.com/one", URIResolver.resolve("wrong", "https://example.com/one"))
        assertEquals("https://example.com/one/two.c", URIResolver.resolve("https://example.com/one/two/", "../two.c"))
        assertEquals("https://example.com/two.c", URIResolver.resolve("https://example.com/one/two", "../two.c"))
        assertEquals("ftp://example.com/one", URIResolver.resolve("ftp://example.com/two/", "../one"))
        assertEquals("ftp://example.com/one/two.c", URIResolver.resolve("ftp://example.com/one/", "./two.c"))
        assertEquals("ftp://example.com/one/two.c", URIResolver.resolve("ftp://example.com/one/", "two.c"))
        // examples taken from rfc3986 section 5.4.2
        assertEquals("http://example.com/g", URIResolver.resolve("http://example.com/b/c/d;p?q", "../../../g"))

        assertEquals("http://example.com/g", URIResolver.resolve("http://example.com/b/c/d;p?q", "/./g"))
        assertEquals("http://example.com/g", URIResolver.resolve("http://example.com/b/c/d;p?q", "/../g"))
        assertEquals("http://example.com/b/c/g.", URIResolver.resolve("http://example.com/b/c/d;p?q", "g."))
        assertEquals("http://example.com/b/c/.g", URIResolver.resolve("http://example.com/b/c/d;p?q", ".g"))
        assertEquals("http://example.com/b/c/g..", URIResolver.resolve("http://example.com/b/c/d;p?q", "g.."))
        assertEquals("http://example.com/b/c/..g", URIResolver.resolve("http://example.com/b/c/d;p?q", "..g"))
        assertEquals("http://example.com/b/g", URIResolver.resolve("http://example.com/b/c/d;p?q", "./../g"))
        assertEquals("http://example.com/b/c/g/", URIResolver.resolve("http://example.com/b/c/d;p?q", "./g/."))
        assertEquals("http://example.com/b/c/g/h", URIResolver.resolve("http://example.com/b/c/d;p?q", "g/./h"))
        assertEquals("http://example.com/b/c/h", URIResolver.resolve("http://example.com/b/c/d;p?q", "g/../h"))
        assertEquals("http://example.com/b/c/g;x=1/y", URIResolver.resolve("http://example.com/b/c/d;p?q", "g;x=1/./y"))
        assertEquals("http://example.com/b/c/y", URIResolver.resolve("http://example.com/b/c/d;p?q", "g;x=1/../y"))
        assertEquals("http://example.com/b/c/g?y/./x", URIResolver.resolve("http://example.com/b/c/d;p?q", "g?y/./x"))
        assertEquals("http://example.com/b/c/g?y/../x", URIResolver.resolve("http://example.com/b/c/d;p?q", "g?y/../x"))
        assertEquals("http://example.com/b/c/g#s/./x", URIResolver.resolve("http://example.com/b/c/d;p?q", "g#s/./x"))
        assertEquals("http://example.com/b/c/g#s/../x", URIResolver.resolve("http://example.com/b/c/d;p?q", "g#s/../x"))
    }

    @Test
    fun stripsControlCharsFromUrls() {
        assertEquals("foo:bar", URIResolver.resolve("\nhttps://\texample.com/", "\r\nfo\to:ba\br"))
    }

    @Test
    fun requiresEscapedSpacesInUrl() {
        val base = "https://example.com/example/"
        assertFailsWith<IllegalArgumentException> { URI(base).resolve("../foo bar/") }
        assertEquals("", URIResolver.resolve(base, "../foo bar/"))
        assertEquals("https://example.com/foo%20bar/", URIResolver.resolve(base, "../foo%20bar/"))
    }
}
