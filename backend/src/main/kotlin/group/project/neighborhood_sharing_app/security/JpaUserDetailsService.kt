package group.project.neighborhood_sharing_app.security

import group.project.neighborhood_sharing_app.enums.AccountStatus
import group.project.neighborhood_sharing_app.repository.UserRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class JpaUserDetailsService(
	private val userRepository: UserRepository
) : UserDetailsService {
	override fun loadUserByUsername(email: String): UserDetails {
		val user = userRepository.findByEmailIgnoreCase(email)?.takeIf { it.deletedAt == null }
			?: throw UsernameNotFoundException("User not found: $email")

		return User.withUsername(user.email).password(user.passwordHash).roles(user.role.name)
			.disabled(user.status == AccountStatus.DELETED).build()
	}
}