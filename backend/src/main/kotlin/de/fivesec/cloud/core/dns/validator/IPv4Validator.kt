package de.fivesec.cloud.core.dns.validator

import de.fivesec.cloud.core.dns.annotation.ValidIPv4Annotation
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.net.Inet4Address
import java.net.InetAddress

class IPv4Validator : ConstraintValidator<ValidIPv4Annotation, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        if (value.isNullOrBlank()) return false

        return try {
            val address = InetAddress.getByName(value)
            address is Inet4Address && address.hostAddress == value
        } catch (e: Exception) {
            false
        }
    }
}