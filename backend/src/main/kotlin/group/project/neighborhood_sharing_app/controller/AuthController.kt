package group.project.neighborhood_sharing_app.controller

import group.project.neighborhood_sharing_app.service.AuthService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.annotation.*

data class RegisterRequest(
	@field:NotBlank val firstName: String,
	@field:NotBlank val lastName: String,
	@field:Email @field:NotBlank val email: String,
	@field:Size(min = 8) @field:NotBlank val password: String,
	@field:NotBlank val apartmentNumber: String,
)

data class LoginRequest(
	@field:NotBlank @field:Email val email: String, @field:NotBlank val password: String
)

data class TokenResponse(
	val accessToken: String
)

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {
	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	fun register(@Valid @RequestBody request: RegisterRequest): TokenResponse {
		val token = authService.register(request)
		return TokenResponse(token)
	}

	@PostMapping("/login")
	fun login(@Valid @RequestBody request: LoginRequest): TokenResponse {
		val token = authService.login(request)
		return TokenResponse(token)
	}

	@ExceptionHandler(AuthenticationException::class)
	fun handleAuthenticationException(ex: AuthenticationException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid email or password")
}