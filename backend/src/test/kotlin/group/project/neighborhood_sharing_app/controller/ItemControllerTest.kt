package group.project.neighborhood_sharing_app.controller

import group.project.neighborhood_sharing_app.TestcontainersConfiguration
import group.project.neighborhood_sharing_app.entity.*
import group.project.neighborhood_sharing_app.enums.AccountStatus
import group.project.neighborhood_sharing_app.enums.RentalStatus
import group.project.neighborhood_sharing_app.enums.UserRole
import group.project.neighborhood_sharing_app.security.JwtTokenService
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import java.time.Instant

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestcontainersConfiguration::class)
class ItemControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val em: EntityManager,
    @Autowired private val tx: TransactionTemplate,
    @Autowired private val jwtTokenService: JwtTokenService
) {
    @BeforeEach
    fun cleanUp() {
        tx.execute {
            em.createQuery("DELETE FROM Rental").executeUpdate()
            em.createQuery("DELETE FROM Item").executeUpdate()
            em.createQuery("DELETE FROM Category").executeUpdate()
            em.createQuery("DELETE FROM User").executeUpdate()
            em.createQuery("DELETE FROM Neighborhood").executeUpdate()
        }
    }

    private fun persistNeighborhood(name: String, address: String = "Street 1") =
        Neighborhood(name = name, address = address).also { em.persist(it) }

    private fun persistUser(
        email: String,
        neighborhood: Neighborhood?,
        role: UserRole = UserRole.RESIDENT
    ) = User(
        neighborhood = neighborhood,
        firstName = "Test",
        lastName = "User",
        apartmentNumber = "1",
        email = email,
        passwordHash = "hash",
        role = role,
        status = AccountStatus.ACTIVE
    ).also { em.persist(it) }

    @Test
    fun `rejects unauthenticated request with 401`() {
        mockMvc.get("/api/items")
            .andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `rejects token for non-existent user with 401`() {
        val fakeUser = User(
            neighborhood = null,
            firstName = "Ghost",
            lastName = "User",
            apartmentNumber = "0",
            email = "ghost@test.pl",
            passwordHash = "hash",
            role = UserRole.RESIDENT,
            status = AccountStatus.ACTIVE
        ).apply { id = 999999L }

        val token = jwtTokenService.generateToken(fakeUser)

        mockMvc.get("/api/items") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `rejects guest user with 403`() {
        val token = tx.execute {
            val n = persistNeighborhood("Neighborhood A")
            val guest = persistUser("guest@test.pl", n, role = UserRole.GUEST)
            jwtTokenService.generateToken(guest)
        }

        mockMvc.get("/api/items") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `rejects resident without neighborhood with 403`() {
        val token = tx.execute {
            val resident = persistUser("homeless@test.pl", neighborhood = null, role = UserRole.RESIDENT)
            jwtTokenService.generateToken(resident)
        }

        mockMvc.get("/api/items") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `rejects incomplete or inverted date range with 400`() {
        val token = tx.execute {
            val n = persistNeighborhood("Neighborhood A")
            val resident = persistUser("dates@test.pl", n)
            jwtTokenService.generateToken(resident)
        }

        mockMvc.get("/api/items?from=2026-12-05T10:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isBadRequest() } }

        mockMvc.get("/api/items?to=2026-12-05T12:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isBadRequest() } }

        mockMvc.get("/api/items?from=2026-12-05T12:00:00Z&to=2026-12-05T10:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isBadRequest() } }

        mockMvc.get("/api/items?from=2026-12-05T10:00:00Z&to=2026-12-05T10:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `filters by query, category, visibility, archive status, and rental availability`() {
        val (token, toolsId) = tx.execute {
            val n1 = persistNeighborhood("Neighborhood 1", "Avenue 1")
            val n2 = persistNeighborhood("Neighborhood 2", "Street 2")

            val resident = persistUser("michael@yahoo.com", n1)
            val otherResident = persistUser("trevor@yahoo.com", n2)

            val tools = Category(name = "Tools").also { em.persist(it) }
            val bags = Category(name = "Bags").also { em.persist(it) }

            val drill = Item(n1, resident, tools, "Cordless Drill").also { em.persist(it) }
            val duffelBag = Item(n1, resident, bags, "Duffel Bag").also { em.persist(it) }
            Item(n1, resident, tools, "Hidden Drill", hidden = true).also { em.persist(it) }
            Item(n1, resident, tools, "Archived Drill", archived = true).also { em.persist(it) }
            Item(n2, otherResident, tools, "Other Neighborhood Drill").also { em.persist(it) }

            // Blocking rental on Duffel Bag
            Rental(
                item = duffelBag,
                borrower = resident,
                periodStart = Instant.parse("2026-12-05T10:00:00Z"),
                periodEnd = Instant.parse("2026-12-06T10:00:00Z"),
                status = RentalStatus.ACCEPTED
            ).also { em.persist(it) }

            // Cancelled rental on Drill should NOT block it
            Rental(
                item = drill,
                borrower = resident,
                periodStart = Instant.parse("2026-12-05T10:00:00Z"),
                periodEnd = Instant.parse("2026-12-06T10:00:00Z"),
                status = RentalStatus.CANCELLED
            ).also { em.persist(it) }

            jwtTokenService.generateToken(resident) to tools.id!!
        }

        // All visible, non-archived items in own neighborhood
        mockMvc.get("/api/items") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
        }

        // Case-insensitive search query
        mockMvc.get("/api/items?q=DRILL") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].name") { value("Cordless Drill") }
        }

        // Category filter
        mockMvc.get("/api/items?category=$toolsId") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].name") { value("Cordless Drill") }
        }

        // Overlapping window excludes Duffel Bag (ACCEPTED) but keeps Drill (CANCELLED)
        mockMvc.get("/api/items?from=2026-12-05T11:00:00Z&to=2026-12-05T13:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].name") { value("Cordless Drill") }
        }

        // Non-overlapping window includes both
        mockMvc.get("/api/items?from=2026-12-07T10:00:00Z&to=2026-12-07T12:00:00Z") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
        }
    }

    @Test
    fun `resident creates item in own neighborhood`() {
        val n = persistNeighborhood("A")
        val user = persistUser("test@test.pl", n)
        val category = Category(name = "Tools").also { em.persist(it) }
        val token = jwtTokenService.generateToken(user)

        mockMvc.post("/api/items") {
            header("Authorization", "Bearer $token")
            contentType = MediaType.APPLICATION_JSON
            content = """{"name":"Wiertarka","categoryId":${category.id}}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.name") { value("Wiertarka") }
            jsonPath("$.ownerId") { value(user.id) }
            jsonPath("$.neighborhoodId") { value(n.id) }
        }
    }

    @Test
    fun `rejects blank name with 400`() {
        val n = persistNeighborhood("A")
        val user = persistUser("test@test.pl", n)
        val category = Category(name = "Tools").also { em.persist(it) }
        val token = jwtTokenService.generateToken(user)

        mockMvc.post("/api/items") {
            header("Authorization", "Bearer $token")
            contentType = MediaType.APPLICATION_JSON
            content = """{"name":"  ","categoryId":${category.id}}"""
        }.andExpect {  status { isBadRequest() } }
    }
}
