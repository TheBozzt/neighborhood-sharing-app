package group.project.neighborhood_sharing_app.repository

import group.project.neighborhood_sharing_app.entity.User
import group.project.neighborhood_sharing_app.enums.AccountStatus
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {
    fun findByEmailIgnoreCase(email: String): User?
    fun existsByEmailIgnoreCase(email: String): Boolean
    fun findByNeighborhoodIdAndStatus(neighborhoodId: Long, status: AccountStatus): List<User>
}