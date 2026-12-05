/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class GlobalLogTest {
    @Before
    @After
    fun reset() {
        GlobalLog.clear()
    }

    @Test
    fun `entries appended from several threads at once are all kept`() {
        val threads = 8
        val perThread = 50
        val pool = Executors.newFixedThreadPool(threads)
        val start = CountDownLatch(1)
        try {
            val tasks =
                (0 until threads).map { thread ->
                    pool.submit {
                        start.await()
                        repeat(perThread) { index -> GlobalLog.append(4, "T$thread", "$index") }
                    }
                }
            start.countDown()
            tasks.forEach { it.get(30, TimeUnit.SECONDS) }
        } finally {
            pool.shutdownNow()
        }

        val entries = GlobalLog.logs.value
        assertEquals(threads * perThread, entries.size)
        (0 until threads).forEach { thread ->
            assertEquals((0 until perThread).map(Int::toString), entries.filter { it.tag == "T$thread" }.map { it.message })
        }
    }

    @Test
    fun `only the newest entries are kept`() {
        repeat(GlobalLog.MAX_ENTRIES + 25) { index -> GlobalLog.append(4, null, "$index") }
        val entries = GlobalLog.logs.value
        assertEquals(GlobalLog.MAX_ENTRIES, entries.size)
        assertEquals("25", entries.first().message)
        assertEquals("${GlobalLog.MAX_ENTRIES + 24}", entries.last().message)
    }
}
