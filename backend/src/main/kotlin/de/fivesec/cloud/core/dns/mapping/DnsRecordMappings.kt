package de.fivesec.cloud.core.dns.mapping

import de.fivesec.cloud.core.dns.dto.*
import de.fivesec.cloud.core.dns.entity.DnsRecordEntity
import de.fivesec.cloud.core.dns.utils.asEnum


fun DnsRecordEntity.asDnsRecordDto(): DnsRecordDto {
    return DnsRecordDto(
        id = id,
        createdAt = createdAt,
        lastUpdatedAt = lastUpdatedAt,
        createdBy = createdBy,
        lastUpdatedBy = lastUpdatedBy,
        zone = zone,
        type = type,
        name = name,
        content = content,
        ttl = ttl,
        priority = priority,
        weight = weight,
        port = port,
        target = target,
        status = status.name
    )
}

fun ADnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        zone = zone,
    )
}

fun AAAADnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        zone = zone,
    )
}

fun TXTDnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        zone = zone,
    )
}

fun CNameDnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        zone = zone,
    )
}

fun SRVDnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        zone = zone,
        priority = priority,
        weight = weight,
        port = port,
        target = target,
        content = target
    )
}

fun NSDnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        zone = zone,
    )
}

fun MXDnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        priority = priority,
        zone = zone,
    )
}

fun PTRDnsRecordRequest.asDnsRecordEntity(): DnsRecordEntity {
    return DnsRecordEntity(
        type = type.asEnum(),
        name = name,
        ttl = ttl,
        content = content,
        zone = zone,
    )
}
