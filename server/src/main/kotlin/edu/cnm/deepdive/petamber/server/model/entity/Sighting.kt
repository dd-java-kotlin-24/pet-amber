package edu.cnm.deepdive.petamber.server.model.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.JsonView
import com.fasterxml.jackson.annotation.Nulls
import edu.cnm.deepdive.petamber.server.view.SightingViews
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import jakarta.validation.groups.Default
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "sighting",
    indexes = [
        Index(columnList = "alert_id"),
        Index(columnList = "spotter_id"),
        Index(columnList = "timestamp"),
        Index(columnList = "latitude, longitude")
    ]
)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonView(SightingViews.Public::class)
class Sighting {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_id", nullable = false, updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    lateinit var alert: Alert

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "spotter_id", nullable = false, updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    lateinit var spotter: UserProfile

    @Column(nullable = false, updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @field:JsonView(SightingViews.Public::class)
    lateinit var timestamp: Instant

    // Create validation rejects unset coordinates.
    @Column(nullable = false, updatable = false)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class)
    @field:JsonSetter(nulls = Nulls.FAIL)
    @field:DecimalMin("-90")
    @field:DecimalMax("90")
    var latitude: Double = Double.NaN

    @Column(nullable = false, updatable = false)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class)
    @field:JsonSetter(nulls = Nulls.FAIL)
    @field:DecimalMin("-180")
    @field:DecimalMax("180")
    var longitude: Double = Double.NaN

    @Column(nullable = true, updatable = false, length = 255)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class)
    @field:Size(max = 255)
    var address: String? = null

    @Column(nullable = true, length = 1024)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class, SightingViews.Update::class)
    @field:Size(max = 1024, groups = [Default::class, SightingViews.Update::class])
    var photoUrl: String? = null

    @Column(nullable = true, length = 255)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class, SightingViews.Update::class)
    @field:Size(max = 255, groups = [Default::class, SightingViews.Update::class])
    var locationDescription: String? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = true, length = 20)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class, SightingViews.Update::class)
    var direction: Direction? = null

    @Column(nullable = true, length = 255)
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class, SightingViews.Update::class)
    @field:Size(max = 255, groups = [Default::class, SightingViews.Update::class])
    var directionNotes: String? = null

    @Column(nullable = true, columnDefinition = "TEXT")
    @field:JsonView(SightingViews.Public::class, SightingViews.Create::class, SightingViews.Update::class)
    var notes: String? = null

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sighting_id", nullable = false, updatable = false)
    @JsonIgnore
    var id: Long? = null

    @Column(nullable = false, updatable = false, unique = true)
    @JsonProperty(value = "key", access = JsonProperty.Access.READ_ONLY)
    var externalKey: UUID? = null

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    open var created: Instant? = null

    @PrePersist
    fun generateFieldValues() {
        if (externalKey == null) {
            externalKey = UUID.randomUUID()
        }
    }

    enum class Direction {
        NORTH,
        NORTHEAST,
        EAST,
        SOUTHEAST,
        SOUTH,
        SOUTHWEST,
        WEST,
        NORTHWEST,
        STATIONARY,
        UNKNOWN
    }

}
