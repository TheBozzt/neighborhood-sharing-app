package group.project.neighborhood_sharing_app.repository

import group.project.neighborhood_sharing_app.entity.Category
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryRepository : JpaRepository<Category, Long>