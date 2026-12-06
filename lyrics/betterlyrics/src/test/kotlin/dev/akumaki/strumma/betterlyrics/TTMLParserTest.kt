/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package dev.akumaki.strumma.betterlyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TTMLParserTest {
    @Test
    fun syllablesOnSeparateFormattedLinesJoinIntoOneWord() {
        val ttml =
            """
            <?xml version="1.0" encoding="utf-8"?>
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="00:00:01.000" end="00:00:05.000">
                    <span begin="00:00:01.000" end="00:00:02.000">mi</span>
                    <span begin="00:00:02.000" end="00:00:03.000">ne,</span>
                  </p>
                </div>
              </body>
            </tt>
            """.trimIndent()

        val lines = TTMLParser.parseTTML(ttml)

        assertEquals(1, lines.size)
        val line = lines.single()
        assertEquals("mine,", line.text)
        assertEquals(1.0, line.startTime, TIME_TOLERANCE)
        assertEquals(5.0, line.endTime, TIME_TOLERANCE)
        assertEquals(listOf("mi", "ne,"), line.words.map { it.text })
        assertEquals(listOf(1.0, 2.0), line.words.map { it.startTime })
        assertEquals(listOf(2.0, 3.0), line.words.map { it.endTime })
        assertFalse(line.words.any { it.isBackground })
    }

    @Test
    fun spaceBetweenSpansOnOneLineSeparatesWords() {
        val ttml =
            """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="00:00:01.000" end="00:00:03.000"><span begin="00:00:01.000" end="00:00:02.000">hello</span> <span begin="00:00:02.000" end="00:00:03.000">world</span></p>
                </div>
              </body>
            </tt>
            """.trimIndent()

        val line = TTMLParser.parseTTML(ttml).single()

        assertEquals("hello world", line.text)
        assertEquals(listOf("hello", "world"), line.words.map { it.text.trim() })
    }

    private companion object {
        const val TIME_TOLERANCE = 0.0001
    }
}
