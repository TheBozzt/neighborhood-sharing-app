package group.project.neighborhood_sharing_app.security

import com.jayway.jsonpath.JsonPath
import group.project.neighborhood_sharing_app.TestcontainersConfiguration
import group.project.neighborhood_sharing_app.controller.LoginRequest
import group.project.neighborhood_sharing_app.controller.RegisterRequest
import group.project.neighborhood_sharing_app.repository.UserRepository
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
import tools.jackson.databind.ObjectMapper

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class AuthFlowTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val objectMapper: ObjectMapper
) {
    @BeforeEach
    fun setup() {
        userRepository.deleteAll()
    }

    private val registerRequest =
        RegisterRequest(firstName = "Jan", lastName = "Kowalksi", email = "admin@sigma.pl", password = "zaq1@WSX", apartmentNumber = "10")

    @Test
    fun `registers, returns token and unlocks protected endpoints`() {
        val response = postJson("/api/auth/register", registerRequest).andExpect { status { isCreated() } }
            .andReturn().response.contentAsString

        val token: String = JsonPath.read(response, "$.accessToken")

        mockMvc.get("/api/protected").andExpect { status { isUnauthorized() } }
        mockMvc.get("/api/protected") { header("Authorization", "Bearer $token") }
            .andExpect { status { isNotFound() } }
    }

    @Test
    fun `blocks duplicate email registration`() {
        postJson("/api/auth/register", registerRequest).andExpect { status { isCreated() } }
        postJson("/api/auth/register", registerRequest).andExpect { status { isConflict() } }
    }

    @Test
    fun `rejects wrong password on login`() {
        val validRequest = LoginRequest(email = "admin@sigma.pl", password = "zaq1@WSX")
        val invalidRequest = LoginRequest("admin@sigma.pl", "zleHaslo")

        postJson("/api/auth/register", registerRequest).andExpect { status { isCreated() } }
        postJson("/api/auth/login", validRequest).andExpect { status { isOk() } }
        postJson("/api/auth/login", invalidRequest).andExpect { status { isUnauthorized() } }
    }

    private fun postJson(url: String, body: Any) = mockMvc.post(url) {
        contentType = MediaType.APPLICATION_JSON
        content = objectMapper.writeValueAsString(body)
    }
}