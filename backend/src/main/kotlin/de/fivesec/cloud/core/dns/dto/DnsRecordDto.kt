package de.fivesec.cloud.core.dns.dto

import de.fivesec.cloud.core.dns.enums.RecordTypesEnum
import java.time.Instant
import java.util.*

data class DnsRecordDto(
    override val id: UUID,
    override val createdAt: Instant,
    override val createdBy: String,
    override val lastUpdatedBy: String,
    override val lastUpdatedAt: Instant,
    val zone: String,
    val type: RecordTypesEnum,
    val name: String,
    val content: String,
    val ttl: Long,
    val priority: Int? = null,
    val weight: Int? = null,
    val port: Int? = null,
    val target: String? = null,
    val status: String,
) : DefaultEntityDto()
