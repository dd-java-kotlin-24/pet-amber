package edu.cnm.deepdive.petamber.server.model.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonProperty.Access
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
import org.hibernate.annotations.CreationTimestamp
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID


@Entity
@Table(
        indexes = [
            Index(columnList = "created")
        ]
    )

@Service
class Channel(
    @Column(unique = true, updatable = true, nullable = false, length = 50)
    var name: String,

    @Column(nullable = true, updatable = true)
    var description: String? = null
) {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "channel_id", nullable = false, updatable = false)
    @JsonIgnore
    var id: Long? = null

    @Column(nullable = false, updatable = false, unique = true)
    @JsonProperty(value = "key", access = JsonProperty.Access.READ_ONLY)
    var externalKey: UUID? = null

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    @JsonProperty(access = Access.READ_ONLY)
    var created: Instant? = null

    @OneToMany(
        mappedBy = "channel",
        fetch = FetchType.LAZY,
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )

    @OrderBy("stored ASC")
    @JsonIgnore
    private val _messages: MutableList<Message> = mutableListOf()

    val messages: List<Message>
    @JsonIgnore
        get() = _messages.toList()

    @PrePersist
    fun generateFieldValues() {
        externalKey = UUID.randomUUID()
    }
}
