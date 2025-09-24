package de.fivesec.cloud.core.dns.annotation

import de.fivesec.cloud.core.dns.validator.IPv4Validator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [IPv4Validator::class])
annotation class ValidIPv4Annotation(
    val message: String = "Not a valid IPv4 address",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)