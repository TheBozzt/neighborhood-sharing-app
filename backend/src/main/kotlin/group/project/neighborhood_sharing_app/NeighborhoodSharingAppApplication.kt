package group.project.neighborhood_sharing_app

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class NeighborhoodSharingAppApplication

fun main(args: Array<String>) {
	runApplication<NeighborhoodSharingAppApplication>(*args)
}
