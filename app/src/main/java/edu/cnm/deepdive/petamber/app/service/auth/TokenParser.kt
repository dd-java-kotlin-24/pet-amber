package edu.cnm.deepdive.petamber.app.service.auth

interface TokenParser {
    fun extractSubject(token: String): String
    fun isExpired(token: String): Boolean
    fun extractName(token: String): String
    fun extractEmail(token: String): String?
    fun extractAvatarUrl(token: String): String?
}
