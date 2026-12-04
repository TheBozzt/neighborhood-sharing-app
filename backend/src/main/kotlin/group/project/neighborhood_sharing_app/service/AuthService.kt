package group.project.neighborhood_sharing_app.service

import group.project.neighborhood_sharing_app.controller.LoginRequest
import group.project.neighborhood_sharing_app.controller.RegisterRequest
import group.project.neighborhood_sharing_app.entity.User
import group.project.neighborhood_sharing_app.repository.UserRepository
import group.project.neighborhood_sharing_app.security.JwtTokenService
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val authenticationManager: AuthenticationManager,
    private val jwtTokenService: JwtTokenService
) {
    fun register(request: RegisterRequest): String {
        val normalizedEmail = request.email.trim().lowercase()

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")
        }

        val user = User(
            neighborhood = null,
            firstName = request.firstName.trim(),
            lastName = request.lastName.trim(),
            apartmentNumber = request.apartmentNumber.trim(),
            email = normalizedEmail,
            passwordHash = passwordEncoder.encode(request.password) ?: error("Failed to encrypt password")
        )

        val savedUser = try {
            userRepository.save(user)
        } catch (ex: DataIntegrityViolationException) {
            if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use", ex)
            }
            throw ex
        }
        return jwtTokenService.generateToken(savedUser)
    }

    fun login(request: LoginRequest): String {
        val normalizedEmail = request.email.trim().lowercase()

        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(normalizedEmail, request.password)
        )

        val user = userRepository.findByEmailIgnoreCase(normalizedEmail) ?: error("User not found")
        return jwtTokenService.generateToken(user)
    }
}