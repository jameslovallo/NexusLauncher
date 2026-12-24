package com.example.data.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CustomShortcutUriTest {

    @Test
    fun `accepts http, https and custom app link schemes`() {
        assertTrue(hasUriScheme("https://example.com/page"))
        assertTrue(hasUriScheme("http://example.com"))
        assertTrue(hasUriScheme("intent:#Intent;end"))
        assertTrue(
            hasUriScheme(
                "rubylight://play?v=1&pc=75B2FC69-041B-DF21-470F-DAB7C9A39D0F" +
                    "&app=E78C5E86-B035-4411-BFFF-ECBC5DE44451&name=BioShock%20Remastered"
            )
        )
    }

    @Test
    fun `rejects values without a scheme`() {
        assertFalse(hasUriScheme(""))
        assertFalse(hasUriScheme("   "))
        assertFalse(hasUriScheme("example.com/page"))
        assertFalse(hasUriScheme("://example.com"))
        assertFalse(hasUriScheme("1abc://host"))
        assertFalse(hasUriScheme("bad scheme://host"))
    }

    @Test
    fun `recognizes moonlight fork game links`() {
        assertTrue(
            isMoonlightForkGameLink(
                "rubylight://play?v=1&pc=75B2FC69-041B-DF21-470F-DAB7C9A39D0F" +
                    "&app=E78C5E86-B035-4411-BFFF-ECBC5DE44451&name=BioShock%20Remastered"
            )
        )
        assertTrue(isMoonlightForkGameLink("nightjar://play?pc=abc&app=123&name=Hades"))
        assertTrue(isMoonlightForkGameLink("moonlight://play?pc=abc&app=123"))
        // A new fork scheme still counts when the link carries the game ids.
        assertTrue(isMoonlightForkGameLink("newfork://play?pc=abc&app=123&name=Hades"))
    }

    @Test
    fun `does not treat web pages or host links as moonlight fork games`() {
        assertFalse(isMoonlightForkGameLink("https://example.com/play?pc=abc&app=123"))
        assertFalse(isMoonlightForkGameLink("rubylight://host?id=1"))
        assertFalse(isMoonlightForkGameLink("rubylight://play"))
        assertFalse(isMoonlightForkGameLink("example.com"))
        assertFalse(isMoonlightForkGameLink("rubylight://"))
    }
}
