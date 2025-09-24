package de.fivesec.cloud.core.dns.configuration

import jakarta.validation.Valid
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "fvsc.dns")
@Validated
data class FvscDnsConfiguration(
    @field:Valid val dnsServerAddress: String,
    @field:Valid val port: Int,
    @field:Valid val dnsKey: String,
    @field:Valid val dnsKeyName: String,
    @field:Valid val authenticationStrategy: String,
    val apiKey: String,
)
