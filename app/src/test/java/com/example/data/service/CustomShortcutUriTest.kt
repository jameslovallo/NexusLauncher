package com.example.data.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
