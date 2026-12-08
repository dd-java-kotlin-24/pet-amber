package edu.cnm.deepdive.petamber.server.model.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonView
import edu.cnm.deepdive.petamber.server.view.AlertViews
import jakarta.persistence.CascadeType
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
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderBy
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import jakarta.validation.groups.Default
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "alert",
    indexes = [
        Index(columnList = "owner_id"),
        Index(columnList = "status")
    ]
)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonView(AlertViews.Public::class)
class Alert {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    lateinit var owner: UserProfile

    @Column(nullable = false, length = 100)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class)
    @field:NotBlank
    @field:Size(max = 100)
    lateinit var petName: String

    @Column(nullable = false, length = 50)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class)
    @field:NotBlank
    @field:Size(max = 50)
    lateinit var species: String

    @Column(nullable = true, length = 100)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class)
    @field:Size(max = 100)
    var breed: String? = null

    @Column(nullable = false, length = 255)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class, AlertViews.Update::class)
    @field:NotBlank(groups = [Default::class, AlertViews.Update::class])
    @field:Size(max = 255, groups = [Default::class, AlertViews.Update::class])
    lateinit var colorMarkings: String

    @Column(nullable = true, length = 255)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class, AlertViews.Update::class)
    @field:Size(max = 255, groups = [Default::class, AlertViews.Update::class])
    var collarDescription: String? = null

    @Column(nullable = false)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class, AlertViews.Update::class)
    var isMicrochipped: Boolean = false

    @Column(nullable = true, length = 1024)
    @field:JsonView(AlertViews.Public::class, AlertViews.Create::class, AlertViews.Update::class)
    @field:Size(max = 1024, groups = [Default::class, AlertViews.Update::class])
    var photoUrl: String? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @field:JsonView(AlertViews.Public::class, AlertViews.Update::class)
    @field:NotNull(groups = [AlertViews.Update::class])
    lateinit var status: Status

    @Column(nullable = true, columnDefinition = "TEXT")
    @field:JsonView(AlertViews.Public::class, AlertViews.Update::class)
    var resolutionNotes: String? = null

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alert_id", nullable = false, updatable = false)
    @JsonIgnore
    var id: Long? = null

    @Column(name = "external_key", nullable = false, updatable = false, unique = true)
    @JsonProperty(value = "key", access = JsonProperty.Access.READ_ONLY)
    var externalKey: UUID? = null

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    open var created: Instant? = null

    @Column(nullable = false)
    @UpdateTimestamp
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    open var updated: Instant? = null

    @OneToMany(
        mappedBy = "alert",
        fetch = FetchType.LAZY,
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    @OrderBy("timestamp DESC")
    @JsonIgnore
    private val _sightings: MutableList<Sighting> = mutableListOf()

    val sightings: List<Sighting>
        @JsonIgnore
        get() = _sightings.toList()

    internal fun initialStatus(): Status = if (::status.isInitialized) status else Status.ACTIVE_SEARCH

    @PrePersist
    fun generateFieldValues() {
        if (externalKey == null) {
            externalKey = UUID.randomUUID()
        }
    }

    enum class Status {
        ACTIVE_SEARCH,
        REUNITED,
        CLOSED
    }

}
