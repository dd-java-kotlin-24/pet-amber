package edu.cnm.deepdive.petamber.app.service.api

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor() : Interceptor {

    @Volatile
    private var bearerToken: String? = null

    fun setToken(token: String?) {
        bearerToken = token?.takeIf { it.isNotBlank() }
    }

    fun clearToken() {
        bearerToken = null
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = bearerToken ?: return chain.proceed(original)
        val authorized = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }
}
