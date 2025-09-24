package de.fivesec.cloud.core.dns.repository

import de.fivesec.cloud.core.dns.entity.DnsRecordEntity
import de.fivesec.cloud.core.dns.enums.RecordStatusEnum
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.util.*

interface DnsRecordRepository : JpaRepository<DnsRecordEntity, UUID> {

    @Modifying
    @Query(
        "UPDATE DnsRecordEntity e SET e.status = :status  WHERE e.id = :id"
    )
    fun updateRecordStatus(status: RecordStatusEnum, id: UUID)

    fun findByIdAndStatus(id: UUID, status: RecordStatusEnum): DnsRecordEntity?
}