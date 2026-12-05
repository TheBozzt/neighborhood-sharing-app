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
@Table(name = "item")
class Item(  @ManyToOne(optional = false)
             @JoinColumn(name = "neighborhood_id")
             var neighborhood: Neighborhood,

             @ManyToOne(optional = false)
             @JoinColumn(name = "owner_id")
             var owner: User,

             @ManyToOne(optional = false)
             @JoinColumn(name = "category_id")
             var category: Category,

             @Column(name = "name", nullable = false)
             var name: String,

             @Column(name = "condition_description", columnDefinition = "text")
             var conditionDescription: String? = null,

             @Column(name = "hidden", nullable = false)
             var hidden: Boolean = false,

             @Column(name = "archived", nullable = false)
             var archived: Boolean = false,

             @Column(name = "photo_urls", columnDefinition = "text")
             var photoUrls: String? = null) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
