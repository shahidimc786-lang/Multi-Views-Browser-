package com.example

import com.example.data.util.YouTubeUrlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeUrlParserTest {
  @Test
  fun parseStandardWatchUrl_returnsVideoId() {
    val parsed = YouTubeUrlParser.parseYouTubeUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=12s")
    assertNotNull(parsed)
    assertEquals("dQw4w9WgXcQ", parsed?.videoId)
    assertFalse(parsed?.isShorts ?: true)
    assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", parsed?.normalizedWatchUrl)
  }

  @Test
  fun parseShortsUrl_detectsShortsFlag() {
    val parsed = YouTubeUrlParser.parseYouTubeUrl("https://youtube.com/shorts/abc123DEF45?feature=share")
    assertNotNull(parsed)
    assertEquals("abc123DEF45", parsed?.videoId)
    assertTrue(parsed?.isShorts ?: false)
    assertEquals("https://www.youtube.com/shorts/abc123DEF45", parsed?.normalizedWatchUrl)
  }

  @Test
  fun parseShortenedYoutuBeUrl_returnsVideoId() {
    val parsed = YouTubeUrlParser.parseYouTubeUrl("youtu.be/9bZkp7q19f0")
    assertNotNull(parsed)
    assertEquals("9bZkp7q19f0", parsed?.videoId)
    assertFalse(parsed?.isShorts ?: true)
  }

  @Test
  fun parseInvalidYouTubeUrl_returnsNull() {
    assertNull(YouTubeUrlParser.parseYouTubeUrl("https://vimeo.com/123456"))
    assertNull(YouTubeUrlParser.parseYouTubeUrl("https://youtube.com/watch?v=short"))
    assertNull(YouTubeUrlParser.parseYouTubeUrl("javascript:alert(1)"))
  }

  @Test
  fun normalizeWebUrl_blocksUnsafeSchemesAndAddsHttps() {
    assertNull(YouTubeUrlParser.normalizeWebUrl("javascript:alert(1)"))
    assertNull(YouTubeUrlParser.normalizeWebUrl("file:///etc/passwd"))
    assertEquals("https://example.com", YouTubeUrlParser.normalizeWebUrl("example.com"))
    assertEquals("https://news.ycombinator.com", YouTubeUrlParser.normalizeWebUrl("https://news.ycombinator.com"))
  }
}
