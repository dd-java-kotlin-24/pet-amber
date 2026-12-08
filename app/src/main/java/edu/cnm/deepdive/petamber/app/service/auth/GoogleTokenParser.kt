package edu.cnm.deepdive.petamber.app.service.auth

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.net.URI
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleTokenParser @Inject constructor() : TokenParser {

    private val mapAdapter = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
        .adapter<Map<String, Any?>>(
            Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        )

    private fun parsePayload(token: String): Map<String, Any?> {
        val parts = token.split('.')
        require(parts.size >= 2) { "Invalid JWT token format." }
        val decoded = Base64.getUrlDecoder().decode(parts[1])
        val json = String(decoded, Charsets.UTF_8)
        return mapAdapter.fromJson(json) ?: throw IllegalArgumentException("Empty JWT payload.")
    }

    override fun extractSubject(token: String): String {
        val subject = parsePayload(token)["sub"] as? String
        return requireNotNull(subject?.takeIf { it.isNotBlank() }) { "Missing JWT subject (sub)." }
    }

    override fun isExpired(token: String): Boolean {
        return try {
            val exp = (parsePayload(token)["exp"] as? Number)?.toLong() ?: return true
            val currentSeconds = System.currentTimeMillis() / 1000
            exp < currentSeconds + 300
        } catch (_: Exception) {
            true
        }
    }

    override fun extractName(token: String): String {
        val payload = parsePayload(token)
        val name = (payload["name"] as? String).orEmpty()
        if (name.isNotBlank()) return name
        val email = (payload["email"] as? String).orEmpty()
        if (email.isNotBlank()) return email
        return "Pet Amber User"
    }

    override fun extractEmail(token: String): String? =
        (parsePayload(token)["email"] as? String)?.takeIf { it.isNotBlank() }

    override fun extractAvatarUrl(token: String): String? {
        val picture = (parsePayload(token)["picture"] as? String)?.takeIf { it.isNotBlank() }
            ?: return null
        return try {
            val uri = URI(picture)
            val scheme = uri.scheme?.lowercase()
            if ((scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()) {
                picture
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
