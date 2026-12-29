@file:OptIn(kotlin.native.concurrent.ObsoleteWorkersApi::class)

package com.fleeksoft.charset

import kotlin.native.concurrent.TransferMode
import kotlin.native.concurrent.Worker
import kotlin.test.*

class CharsetConcurrencyTest {
    @Test
    fun concurrentLookupsReturnRequestedName() {
        val names = listOf("UTF-8", "US-ASCII", "UTF-16", "ISO-8859-1")
        names.forEach { assertEquals(it, Charsets.forName(it).name()) }
        val workers = List(4) { Worker.start() }
        try {
            val jobs = workers.mapIndexed { id, worker ->
                worker.execute(TransferMode.SAFE, { id to names }) { (index, keys) ->
                    var mismatch: String? = null
                    for (i in 0 until 25000) {
                        val key = keys[(index + i) % keys.size]
                        val actual = Charsets.forName(key).name()
                        if (key != actual) {
                            mismatch = "Requested $key, received $actual at iteration $i"
                            break
                        }
                    }
                    mismatch
                }
            }
            val errors = jobs.mapNotNull { it.result }
            assertTrue(errors.isEmpty(), errors.joinToString())
        } finally {
            workers.forEach { it.requestTermination().result }
        }
    }
}
