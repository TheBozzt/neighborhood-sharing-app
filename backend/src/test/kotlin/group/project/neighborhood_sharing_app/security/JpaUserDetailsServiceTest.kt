package group.project.neighborhood_sharing_app.security

import group.project.neighborhood_sharing_app.entity.User
import group.project.neighborhood_sharing_app.repository.UserRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.BDDMockito.given
import org.mockito.Mockito.mock
import org.springframework.security.core.userdetails.UsernameNotFoundException
import java.time.Instant

class JpaUserDetailsServiceTest {
    private val repo = mock(UserRepository::class.java)
    private val service = JpaUserDetailsService(repo)

    @Test
    fun `rejects soft-deleted user`() {
        given(repo.findByEmailIgnoreCase("jan@wp.pl")).willReturn(
            User(
                neighborhood = null,
                firstName = "Jan",
                lastName = "Kowalski",
                email = "jan@wp.pl",
                apartmentNumber = null,
                passwordHash = "hash",
                deletedAt = Instant.now(),
            )
        )

        assertThrows<UsernameNotFoundException> {
            service.loadUserByUsername("jan@wp.pl")
        }
    }
}