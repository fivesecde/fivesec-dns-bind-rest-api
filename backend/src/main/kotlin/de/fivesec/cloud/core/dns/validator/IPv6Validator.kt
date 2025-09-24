package de.fivesec.cloud.core.dns.validator

import de.fivesec.cloud.core.dns.annotation.ValidIPv6Annotation
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.net.Inet6Address
import java.net.InetAddress

class IPv6Validator : ConstraintValidator<ValidIPv6Annotation, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        if (value.isNullOrBlank()) return false

        return try {
            val address = InetAddress.getByName(value)
            address is Inet6Address
        } catch (e: Exception) {
            false
        }
    }
}