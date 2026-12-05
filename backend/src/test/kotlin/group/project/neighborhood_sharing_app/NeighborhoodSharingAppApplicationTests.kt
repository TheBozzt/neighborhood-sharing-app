package group.project.neighborhood_sharing_app

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class NeighborhoodSharingAppApplicationTests {

	@Test
	fun contextLoads() {
	}

}
