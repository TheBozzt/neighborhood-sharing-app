package group.project.neighborhood_sharing_app.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "message")
class Message(
    @ManyToOne(optional = false)
    @JoinColumn(name = "rental_id")
    var rental : Rental,


    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    var author: User,

    @Column(name = "content", columnDefinition = "text")
    var content: String?,

    @Column(name = "attachment_url")
    var attachmentUrl: String? = null,

    @Column(name = "sent_at", nullable = false)
    var sentAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
