package group.project.neighborhood_sharing_app.entity

import jakarta.persistence.Column
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import java.time.Clock
import java.time.Instant

class Announcement(
    @ManyToOne()
    @JoinColumn(name = "neighborhood_id")
    var neighborhood: Neighborhood,

    @ManyToOne()
    @JoinColumn(name = "user_id")
    var user : User,

    @Column(name = "Content", nullable = false)
    var content : String,

    @Column(name = "Created_at", nullable = false)
    var createdAt : Instant = Instant.now()


) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}