package edu.cnm.deepdive.petamber.server.model.entity

import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

/** Maps Kotlin instants to timestamps that JPA can generate and compare. */
@Converter(autoApply = true)
internal class KotlinInstantConverter : AttributeConverter<Instant, java.time.Instant> {
    override fun convertToDatabaseColumn(attribute: Instant?): java.time.Instant? = attribute?.toJavaInstant()

    override fun convertToEntityAttribute(dbData: java.time.Instant?): Instant? = dbData?.toKotlinInstant()
}
