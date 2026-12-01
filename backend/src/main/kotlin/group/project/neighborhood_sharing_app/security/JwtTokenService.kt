package group.project.neighborhood_sharing_app.security

import group.project.neighborhood_sharing_app.entity.User
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class JwtTokenService(
	private val jwtEncoder: JwtEncoder, private val jwtProperties: JwtProperties
) {
	fun generateToken(user: User): String {
		val now = Instant.now()
		val claims = JwtClaimsSet.builder().issuer("neighborhood-sharing-app").issuedAt(now)
			.expiresAt(now.plus(jwtProperties.expiration)).subject(user.id.toString()).claim("email", user.email)
			.claim("scope", "ROLE_${user.role.name}").build()

		val header = JwsHeader.with(MacAlgorithm.HS256).build()
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
	}
}