package edu.cnm.deepdive.petamber.server.service

import org.springframework.context.annotation.Profile
import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import java.util.Collections

@Service
@Profile("service")
class JwtConverter(private val userProfileService: UserProfileService) :
    Converter<Jwt, UsernamePasswordAuthenticationToken> {

    override fun convert(source: Jwt): UsernamePasswordAuthenticationToken {
        val grants = Collections.singleton(SimpleGrantedAuthority("ROLE_USER"))
        val user = userProfileService.getOrCreateUserProfile(
            oauthKey = source.subject as String,
            displayName = source.getClaimAsString("name") as String,
            email = source.getClaimAsString("email") as String,
            phoneNumber = source.getClaimAsString("phone_number") as? String,
            avatarUrl = source.getClaimAsString("picture") as? String,
        )
        return UsernamePasswordAuthenticationToken(user, source.tokenValue, grants)
    }


}