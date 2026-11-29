package group.project.neighborhood_sharing_app.repository

import group.project.neighborhood_sharing_app.entity.Neighborhood
import org.springframework.data.jpa.repository.JpaRepository


interface NeighborhoodRepository : JpaRepository<Neighborhood, Long>