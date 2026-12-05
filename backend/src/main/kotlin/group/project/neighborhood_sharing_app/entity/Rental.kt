package group.project.neighborhood_sharing_app.entity

import group.project.neighborhood_sharing_app.enums.RentalStatus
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
import java.time.Instant


@Entity
@Table(name = "rental")
class Rental(
    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id")
    var item: Item,

    @ManyToOne(optional = false)
    @JoinColumn(name = "borrower_id")
    var borrower: User,

    @Column(name = "period_start", nullable = false)
    var periodStart: Instant,

    @Column(name = "period_end", nullable = false)
    var periodEnd: Instant,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: RentalStatus = RentalStatus.PENDING,

    @Column(name = "rated_by_owner", nullable = false)
    var ratedByOwner: Boolean = false,

    @Column(name = "rated_by_borrower", nullable = false)
    var ratedByBorrower: Boolean = false,

    @Column(name = "handover_photo_urls", columnDefinition = "text")
    var handoverPhotoUrls: String? = null,

    @Column(name = "return_photo_urls", columnDefinition = "text")
    var returnPhotoUrls: String? = null,


) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}