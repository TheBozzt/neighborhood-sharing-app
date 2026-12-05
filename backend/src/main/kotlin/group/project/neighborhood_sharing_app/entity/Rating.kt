package group.project.neighborhood_sharing_app.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "rating")
class Rating(
    @ManyToOne(optional = false)
    @JoinColumn(name = "rental_id")
    var rental: Rental,

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    var author: User,

    @ManyToOne(optional = false)
    @JoinColumn(name = "rated_user_id")
    var ratedUser: User,

    @Column(name = "stars", nullable = false)
    var stars: Short,

    @Column(name = "comment")
    var comment: String? = null,

    @Column(name = "hidden", nullable = false)
    var hidden: Boolean = true,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}