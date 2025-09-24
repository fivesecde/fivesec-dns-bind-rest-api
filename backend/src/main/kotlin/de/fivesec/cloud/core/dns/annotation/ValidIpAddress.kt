package de.fivesec.cloud.core.dns.annotation

import de.fivesec.cloud.core.dns.validator.IPValidator
import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [IPValidator::class])
annotation class ValidIpAddress(
    val message: String = "Not a valid ip address",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)