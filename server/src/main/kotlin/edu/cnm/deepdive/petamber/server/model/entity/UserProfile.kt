package edu.cnm.deepdive.petamber.server.model.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyOrder
import com.fasterxml.jackson.annotation.JsonView
import edu.cnm.deepdive.petamber.server.view.UserProfileViews
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderBy
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "user_profile",
    indexes = [
        Index(columnList = "oauth_key"),
        Index(columnList = "email")
    ]
)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonView(UserProfileViews.Public::class)
class UserProfile(

) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_profile_id", nullable = false, updatable = false)
    @JsonIgnore
    var id: Long? = null

    @Column(nullable = false, updatable = false, unique = true, length = 30)
    @JsonProperty(value = "key", access = JsonProperty.Access.READ_ONLY)
    var externalKey: UUID? = null

    @Column(nullable = false, updatable = false, unique = true, length = 255)
    @JsonIgnore
    var oauthKey: String? = null

    @Column(nullable = false, length = 100)
    @field:NotBlank
    @field:Size(max = 100)
    lateinit var displayName: String

    @Column(nullable = false, unique = true, length = 255)
    @field:NotBlank
    @field:Email
    @field:Size(max = 255)
    @JsonView(UserProfileViews.Restricted::class)
    lateinit var email: String

    @Column(nullable = true, length = 1024)
    @field:Size(max = 1024)
    var avatarUrl: String? = null

    @Column(nullable = true, length = 30)
    @field:Size(max = 30)
    @JsonView(UserProfileViews.Restricted::class)
    var phoneNumber: String? = null

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    @JsonIgnore
    open var created: Instant? = null

    @OneToMany(
        mappedBy = "owner",
        fetch = FetchType.LAZY,
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    @OrderBy("created DESC")
    @JsonIgnore
    private var _alerts: MutableList<Alert> = mutableListOf()

    val alerts: List<Alert>
        @JsonIgnore
        get() = _alerts.toList()

    @OneToMany(
        mappedBy = "spotter",
        fetch = FetchType.LAZY,
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    @OrderBy("timestamp DESC")
    @JsonIgnore
    private var _sightings: MutableList<Sighting> = mutableListOf()

    val sightings: List<Sighting>
        @JsonIgnore
        get() = _sightings.toList()

    @PrePersist
    fun generateFieldValues() {
        if (externalKey == null) {
            externalKey = UUID.randomUUID()
        }
    }

}
