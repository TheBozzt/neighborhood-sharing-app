package group.project.neighborhood_sharing_app.entity

import group.project.neighborhood_sharing_app.enums.ReportDecision
import group.project.neighborhood_sharing_app.enums.ReportReason
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "report")
class Report(
    @ManyToOne()
    @JoinColumn(name = "rental_id")
    var rental: Rental?,

    @ManyToOne(optional = false)
    @JoinColumn(name = "reporter_id")
    var reporter: User,

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false)
    var reason: ReportReason,

    @Column(name = "description", nullable = false, columnDefinition = "text")
    var description: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "decision")
    var decision: ReportDecision? = null,

    @Column(name = "justification", columnDefinition = "text")
    var justification: String? = null,

    @Column(name = "photo_urls", columnDefinition = "text")
    var photoUrls: String? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}