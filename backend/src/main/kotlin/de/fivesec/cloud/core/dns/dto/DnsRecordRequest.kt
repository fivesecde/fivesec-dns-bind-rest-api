package de.fivesec.cloud.core.dns.dto

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import de.fivesec.cloud.core.dns.annotation.ValidIPv4Annotation
import de.fivesec.cloud.core.dns.annotation.ValidIPv6Annotation
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.hibernate.validator.constraints.Length

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type",
    visible = true
)
@JsonSubTypes(
    JsonSubTypes.Type(value = ADnsRecordRequest::class, name = "A"),
    JsonSubTypes.Type(value = AAAADnsRecordRequest::class, name = "AAAA"),
    JsonSubTypes.Type(value = CNameDnsRecordRequest::class, name = "CNAME"),
    JsonSubTypes.Type(value = TXTDnsRecordRequest::class, name = "TXT"),
    JsonSubTypes.Type(value = SRVDnsRecordRequest::class, name = "SRV"),
    JsonSubTypes.Type(value = NSDnsRecordRequest::class, name = "NS"),
    JsonSubTypes.Type(value = MXDnsRecordRequest::class, name = "MX"),
    JsonSubTypes.Type(value = PTRDnsRecordRequest::class, name = "PTR")
)
sealed class DnsRecordRequest {
    @get:NotBlank(message = "Name is required")
    abstract val name: String

    @get:Min(value = 1, message = "TTL must be at least 1")
    @get:Max(value = 2147483647, message = "TTL limit reached")
    abstract val ttl: Long
    abstract val type: String
}

data class ADnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @field:ValidIPv4Annotation
    val content: String,
    val zone: String
) : DnsRecordRequest() {
    override val type: String = "A"
}

data class AAAADnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @field:ValidIPv6Annotation
    val content: String,
    val zone: String
) : DnsRecordRequest() {
    override val type: String = "AAAA"
}

data class CNameDnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @field:Length(
        min = 1,
        max = 255,
        message = "Content must be at least 1 characters and must not be greater than 255 characters"
    )
    val content: String,
    val zone: String
) : DnsRecordRequest() {
    override val type: String = "CNAME"
}

data class TXTDnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @field:Length(
        min = 1,
        max = 255,
        message = "Content must be at least 1 characters and must not be greater than 255 characters"
    )
    val content: String,
    val zone: String
) : DnsRecordRequest() {
    override val type: String = "TXT"
}

data class SRVDnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @get:Min(0) @get:Max(65535)
    val priority: Int,

    @get:Min(0) @get:Max(65535)
    val weight: Int,

    @get:Min(1) @get:Max(65535)
    val port: Int,

    @field:Length(
        min = 1,
        max = 255,
        message = "Target must be at least 1 characters and must not be greater than 255 characters"
    )
    val target: String,

    val zone: String
) : DnsRecordRequest() {
    override val type: String = "SRV"
}

data class NSDnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @field:Length(
        min = 1,
        max = 255,
        message = "Content must be at least 1 characters and must not be greater than 255 characters"
    )
    val content: String,
    val zone: String
) : DnsRecordRequest() {
    override val type: String = "NS"
}

data class MXDnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @get:Min(0) @get:Max(65535)
    val priority: Int,

    @field:Length(
        min = 1,
        max = 255,
        message = "Content must be at least 1 characters and must not be greater than 255 characters"
    )
    val content: String,

    val zone: String
) : DnsRecordRequest() {
    override val type: String = "MX"
}

data class PTRDnsRecordRequest(
    override val name: String,
    override val ttl: Long,

    @field:Length(
        min = 1,
        max = 255,
        message = "Content must be at least 1 characters and must not be greater than 255 characters"
    )
    val content: String,

    val zone: String
) : DnsRecordRequest() {
    override val type: String = "PTR"
}