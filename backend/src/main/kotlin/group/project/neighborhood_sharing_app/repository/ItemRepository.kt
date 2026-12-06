package group.project.neighborhood_sharing_app.repository

import group.project.neighborhood_sharing_app.entity.Item
import group.project.neighborhood_sharing_app.enums.RentalStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant

interface ItemRepository : JpaRepository<Item, Long> {
    @Query(
        """
        SELECT i FROM Item i
        WHERE i.neighborhood.id = :neighborhoodId
          AND i.hidden = false
          AND i.archived = false
          AND LOWER(i.name) LIKE LOWER(CONCAT('%', COALESCE(:q, ''), '%'))
          AND i.category.id = COALESCE(:categoryId, i.category.id)
          AND NOT EXISTS (
            SELECT r FROM Rental r
            WHERE r.item = i
              AND r.status IN :blockingStatuses
              AND r.periodStart < COALESCE(:to, r.periodStart)
              AND r.periodEnd > COALESCE(:from, r.periodEnd)
          )
        """
    )

    fun searchCatalog(
        neighborhoodId: Long,
        q: String?,
        categoryId: Long?,
        from: Instant?,
        to: Instant?,
        blockingStatuses: Collection<RentalStatus>
    ): List<Item>
}