package de.fivesec.cloud.core.dns.dto

import java.time.Instant
import java.util.*

sealed class DefaultEntityDto {
    abstract val id: UUID
    abstract val createdAt: Instant
    abstract val lastUpdatedAt: Instant
    abstract val createdBy: String
    abstract val lastUpdatedBy: String
}
