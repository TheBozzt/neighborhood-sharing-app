package group.project.neighborhood_sharing_app.controller

import group.project.neighborhood_sharing_app.entity.Category
import group.project.neighborhood_sharing_app.entity.Item
import group.project.neighborhood_sharing_app.entity.Neighborhood
import group.project.neighborhood_sharing_app.entity.Rental
import group.project.neighborhood_sharing_app.entity.User
import group.project.neighborhood_sharing_app.enums.AccountStatus
import group.project.neighborhood_sharing_app.enums.RentalStatus
import group.project.neighborhood_sharing_app.enums.UserRole
import group.project.neighborhood_sharing_app.security.JwtTokenService
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import java.time.Instant

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ItemControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val em: EntityManager,
    @Autowired private val tx: TransactionTemplate,
    @Autowired private val jwtTokenService: JwtTokenService
) {
    @Test
    fun `resident gets only visible available items in own neighborhood`() {
        val token = tx.execute {
            val n1 = Neighborhood(
                name = "Neighborhood 1",
                address = "Avenue 1"
            ).also { em.persist(it) }
            val n2 = Neighborhood(
                name = "Neighborhood B",
                address = "Street 2"
            ).also { em.persist(it) }

            val resident = User(
                neighborhood = n1,
                firstName = "Michael",
                lastName = "DeSanta",
                apartmentNumber = "1",
                email = "michael@yahoo.com",
                passwordHash = "hash1",
                role = UserRole.RESIDENT,
                status = AccountStatus.ACTIVE
            ).also { em.persist(it) }

            val otherResident = User(
                neighborhood = n2,
                firstName = "Trevor",
                lastName = "Phillips",
                apartmentNumber = "2",
                email = "trevor@yahoo.com",
                passwordHash = "hash2",
                role = UserRole.RESIDENT,
                status = AccountStatus.ACTIVE
            ).also { em.persist(it) }

            val bag = Category(name = "Bag").also { em.persist(it) }

            val duffelBag = Item(
                n1, resident, bag, "Duffel Bag"
            ).also { em.persist(it) }

            Item(
                n1,
                resident,
                bag,
                "Hidden bag",
                hidden = true
            ).also { em.persist(it) }
            Item(
                n2,
                otherResident,
                bag,
                "Other bag"
            ).also { em.persist(it) }

            Rental(
                item = duffelBag,
                borrower = resident,
                periodStart = Instant.parse("2026-12-05T10:00:00Z"),
                periodEnd = Instant.parse("2026-12-06T10:00:00Z"),
                status = RentalStatus.ACCEPTED
            ).also { em.persist(it) }

            jwtTokenService.generateToken(resident)
        }

        mockMvc.get("/api/items") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].name") { value("Duffel Bag") }
        }

        mockMvc.get("/api/items?from=2026-12-03T11:00:00Z&to=2026-12-05T13:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(0) }
        }
    }
}
