package group.project.neighborhood_sharing_app.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Clock
import java.time.Instant

@Entity
@Table(name = "announcement")
class Announcement(
    @ManyToOne(optional = false)
    @JoinColumn(name = "neighborhood_id")
    var neighborhood: Neighborhood,

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    var user : User,

    @Column(name = "content", nullable = false, columnDefinition = "text")
    var content : String,

    @Column(name = "created_at", nullable = false)
    var createdAt : Instant = Instant.now()


) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
