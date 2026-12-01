package group.project.neighborhood_sharing_app.security

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "app.security.jwt")
data class JwtProperties(
	val secret: String,
	val expiration: Duration = Duration.ofMinutes(60),
) {
	init {
		require(secret.toByteArray().size >= 32) {
			"JWT secret must be at least 32 bytes long"
		}
	}
}