package group.project.neighborhood_sharing_app.service

import group.project.neighborhood_sharing_app.enums.RentalStatus
import group.project.neighborhood_sharing_app.enums.UserRole
import group.project.neighborhood_sharing_app.repository.ItemRepository
import group.project.neighborhood_sharing_app.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.Instant


data class ItemCatalogResponse(
    val id: Long,
    val name: String,
    val conditionDescription: String?,
    val categoryId: Long,
    val categoryName: String,
    val ownerId: Long,
    val ownerFirstName: String,
    val photoUrls: String?
)

@Service
class ItemService(
    private val itemRepository: ItemRepository,
    private val userRepository: UserRepository
) {
    @Transactional(readOnly = true)
    fun getCatalog(
        userId: Long,
        query: String?,
        categoryId: Long?,
        from: Instant?,
        to: Instant?
    ): List<ItemCatalogResponse> {
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found") }

        if (user.role != UserRole.RESIDENT && user.role != UserRole.MODERATOR) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only residents can browse the catalog")
        }

        val neighborhoodId = user.neighborhood?.id
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not assigned to a neighborhood")

        if ((from == null) != (to == null)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Both 'od' and 'do' must be provided together")
        }
        if (from != null && !from.isBefore(to)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must be before 'to'")
        }

        val blockingStatuses = listOf(
            RentalStatus.PENDING,
            RentalStatus.ACCEPTED,
            RentalStatus.HANDED_OVER
        )

        return itemRepository.searchCatalog(
            neighborhoodId = neighborhoodId,
            q = query?.trim()?.takeIf { it.isNotEmpty() },
            categoryId = categoryId,
            from = from,
            to = to,
            blockingStatuses = blockingStatuses
        ).map { item ->
            ItemCatalogResponse(
                id = item.id ?: error("Item missing id"),
                name = item.name,
                conditionDescription = item.conditionDescription,
                categoryId = item.category.id ?: error("Category missing id"),
                categoryName = item.category.name,
                ownerId = item.owner.id ?: error("Owner missing id"),
                ownerFirstName = item.owner.firstName,
                photoUrls = item.photoUrls
            )
        }
    }
}