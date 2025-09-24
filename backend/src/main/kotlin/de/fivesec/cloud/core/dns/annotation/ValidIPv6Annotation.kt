package de.fivesec.cloud.core.dns.annotation

import de.fivesec.cloud.core.dns.validator.IPv6Validator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [IPv6Validator::class])
annotation class ValidIPv6Annotation(
    val message: String = "Not a valid IPv6 address",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)