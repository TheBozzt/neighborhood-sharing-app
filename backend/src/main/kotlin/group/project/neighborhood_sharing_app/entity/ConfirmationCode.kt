package group.project.neighborhood_sharing_app.entity

import group.project.neighborhood_sharing_app.enums.ExchangeStage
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
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant

@Entity
@Table(name = "confirmation_code")
class ConfirmationCode(
    @ManyToOne(optional = false)
    @JoinColumn(name = "rental_id")
    var rental: Rental,

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false)
    var stage: ExchangeStage,

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    var tokenHash: String,

    @Column(name = "valid_until", nullable = false)
    var validUntil: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}