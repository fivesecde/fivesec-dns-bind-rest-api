package de.fivesec.cloud.core.dns.validator

import de.fivesec.cloud.core.dns.annotation.ValidIpAddress
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress

class IPValidator : ConstraintValidator<ValidIpAddress, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        if (value.isNullOrBlank()) return false

        return try {
            when (val address = InetAddress.getByName(value)) {
                is Inet4Address -> address.hostAddress == value
                is Inet6Address -> true
                else -> false
            }
        } catch (e: Exception) {
            false
        }
    }
}