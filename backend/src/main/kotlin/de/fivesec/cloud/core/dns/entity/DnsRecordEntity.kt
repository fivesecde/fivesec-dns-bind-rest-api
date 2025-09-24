package de.fivesec.cloud.core.dns.entity

import de.fivesec.cloud.core.dns.enums.RecordStatusEnum
import de.fivesec.cloud.core.dns.enums.RecordTypesEnum
import de.fivesec.cloud.core.dns.utils.BaseEntity
import de.fivesec.cloud.core.dns.utils.BaseEntityProvider
import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "dns_records")
class DnsRecordEntity(
    @Id
    @Column(columnDefinition = "uuid", name = "id", unique = true, nullable = false)
    var id: UUID = UUID.randomUUID(),

    @Column(columnDefinition = "text", nullable = false, name = "zone")
    var zone: String,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "text", nullable = false, name = "type")
    var type: RecordTypesEnum,

    @Column(columnDefinition = "text", nullable = false, name = "name")
    var name: String,

    @Column(columnDefinition = "text", nullable = false, name = "content")
    var content: String,

    @Column(nullable = false, name = "ttl")
    var ttl: Long,

    @Column(nullable = true, name = "priority")
    var priority: Int? = null,

    @Column(nullable = true, name = "weight")
    var weight: Int? = null,

    @Column(nullable = true, name = "port")
    var port: Int? = null,

    @Column(columnDefinition = "text", nullable = true, name = "target")
    var target: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "text", nullable = false, name = "status")
    var status: RecordStatusEnum = RecordStatusEnum.CREATED,
) : BaseEntity(
    BaseEntityProvider.createdAt(),
    BaseEntityProvider.lastUpdatedAt(),
    BaseEntityProvider.createdBy(),
    BaseEntityProvider.lastUpdatedBy(),
)