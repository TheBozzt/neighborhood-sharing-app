package group.project.neighborhood_sharing_app.service

import group.project.neighborhood_sharing_app.entity.Item
import group.project.neighborhood_sharing_app.entity.User
import group.project.neighborhood_sharing_app.enums.RentalStatus
import group.project.neighborhood_sharing_app.enums.UserRole
import group.project.neighborhood_sharing_app.repository.CategoryRepository
import group.project.neighborhood_sharing_app.repository.ItemRepository
import group.project.neighborhood_sharing_app.repository.UserRepository
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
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

data class CreateItemRequest(
    @field:NotBlank @field:Size(max = 255) val name: String,
    @field:Size(max = 2000) val conditionDescription: String? = null,
    @field:Positive val categoryId: Long,
    val photoUrls: String? = null
)

data class ItemResponse(
    val id: Long,
    val name: String,
    val conditionDescription: String?,
    val categoryId: Long,
    val categoryName: String,
    val ownerId: Long,
    val neighborhoodId: Long,
    val hidden: Boolean,
    val archived: Boolean,
    val photoUrls: String?
)

@Service
class ItemService(
    private val itemRepository: ItemRepository,
    private val userRepository: UserRepository,
    private val categoryRepository: CategoryRepository
) {
    private fun requireResident(userId: Long): User {
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found") }

        if (user.role != UserRole.RESIDENT && user.role != UserRole.MODERATOR) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only residents can perform this action")
        }
        if (user.neighborhood == null) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not assigned to a neighborhood")
        }
        return user
    }

    @Transactional
    fun createItem(userId: Long, request: CreateItemRequest): ItemResponse {
        val user = requireResident(userId)
        val neighborhood = user.neighborhood
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not assigned to a neighborhood")

        val category = categoryRepository.findById(request.categoryId)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found") }

        val item = itemRepository.save(
            Item(
                neighborhood = neighborhood,
                owner = user,
                category = category,
                name = request.name.trim(),
                conditionDescription = request.conditionDescription?.trim()?.takeIf { it.isNotEmpty() },
                photoUrls = request.photoUrls?.trim()?.takeIf { it.isNotEmpty() }
            )
        )

        return ItemResponse(
            id = item.id ?: error("Item missing id"),
            name = item.name,
            conditionDescription = item.conditionDescription,
            categoryId = category.id ?: error("Category missing id"),
            categoryName = category.name,
            ownerId = user.id ?: error("Owner missing id"),
            neighborhoodId = neighborhood.id ?: error("Neighborhood missing id"),
            hidden = item.hidden,
            archived = item.archived,
            photoUrls = item.photoUrls
        )
    }

    @Transactional(readOnly = true)
    fun getCatalog(
        userId: Long,
        query: String?,
        categoryId: Long?,
        from: Instant?,
        to: Instant?
    ): List<ItemCatalogResponse> {
        val user = requireResident(userId)

        if (user.role != UserRole.RESIDENT && user.role != UserRole.MODERATOR) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only residents can browse the catalog")
        }

        val neighborhoodId = user.neighborhood?.id
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not assigned to a neighborhood")

        if ((from == null) != (to == null)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Both 'from' and 'to' must be provided together")
        }
        if (from != null && !from.isBefore(to)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must be before 'to'")
        }

        val blockingStatuses = listOf(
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