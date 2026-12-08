package edu.cnm.deepdive.petamber.app.service.auth

import android.util.Base64
import org.json.JSONObject
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleTokenParser @Inject constructor() : TokenParser {

    private fun parsePayload(token: String): JSONObject {
        val parts = token.split('.')
        require(parts.size >= 2) { "Invalid JWT token format." }
        val payload = parts[1]
        val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP)
        val json = String(decoded, Charsets.UTF_8)
        return JSONObject(json)
    }

    override fun extractSubject(token: String): String {
        return parsePayload(token).getString("sub")
    }

    override fun isExpired(token: String): Boolean {
        return try {
            val exp = parsePayload(token).optLong("exp")
            exp < (System.currentTimeMillis() / 1000) + 300
        } catch (_: Exception) {
            true
        }
    }

    override fun extractName(token: String): String {
        val json = parsePayload(token)
        val name = json.optString("name", "")
        return if (name.isBlank()) {
            json.optString("email", "Pet Amber User")
        } else {
            name
        }
    }

    override fun extractEmail(token: String): String? {
        val email = parsePayload(token).optString("email", "")
        return email.takeIf { it.isNotBlank() }
    }

    override fun extractAvatarUrl(token: String): String? {
        val picture = parsePayload(token).optString("picture", "")
        if (picture.isBlank()) return null
        return try {
            val uri = URI(picture)
            val scheme = uri.scheme?.lowercase()
            if ((scheme == "http" || scheme == "https") && uri.host != null) picture else null
        } catch (_: Exception) {
            null
        }
    }
}