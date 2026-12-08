package edu.cnm.deepdive.petamber.app.service.auth

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Base64

class GoogleTokenParserTest {

    private val parser = GoogleTokenParser()

    private fun buildJwt(payloadJson: String): String {
        val header = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("""{"alg":"RS256","typ":"JWT"}""".toByteArray(Charsets.UTF_8))
        val payload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(payloadJson.toByteArray(Charsets.UTF_8))
        return "$header.$payload.signature"
    }

    @Test
    fun extractClaims_validPayload() {
        val futureExp = (System.currentTimeMillis() / 1000) + 3600
        val token = buildJwt(
            """
            {
              "sub": "117975857457354160610",
              "name": "Test User",
              "email": "petamber2026@gmail.com",
              "picture": "https://example.com/avatar.png",
              "exp": $futureExp
            }
            """.trimIndent()
        )

        assertEquals("117975857457354160610", parser.extractSubject(token))
        assertEquals("Test User", parser.extractName(token))
        assertEquals("petamber2026@gmail.com", parser.extractEmail(token))
        assertEquals("https://example.com/avatar.png", parser.extractAvatarUrl(token))
        assertFalse(parser.isExpired(token))
    }

    @Test
    fun isExpired_withinFiveMinuteBuffer_returnsTrue() {
        val nearExp = (System.currentTimeMillis() / 1000) + 120
        val token = buildJwt("""{"sub":"123","exp":$nearExp}""")
        assertTrue(parser.isExpired(token))
    }

    @Test
    fun extractAvatarUrl_nonHttpScheme_returnsNull() {
        val token = buildJwt("""{"sub":"123","picture":"javascript:alert(1)"}""")
        assertNull(parser.extractAvatarUrl(token))
    }

    @Test
    fun extractName_fallsBackToEmailThenDefault() {
        val emailOnly = buildJwt("""{"sub":"123","email":"fallback@example.com"}""")
        val emptyName = buildJwt("""{"sub":"123"}""")
        assertEquals("fallback@example.com", parser.extractName(emailOnly))
        assertEquals("Pet Amber User", parser.extractName(emptyName))
    }
}
