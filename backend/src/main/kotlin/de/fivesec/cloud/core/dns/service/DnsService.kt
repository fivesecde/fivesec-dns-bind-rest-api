package de.fivesec.cloud.core.dns.service

import de.fivesec.cloud.core.dns.component.DnsUpdateClientComponent
import de.fivesec.cloud.core.dns.dto.*
import de.fivesec.cloud.core.dns.entity.DnsRecordEntity
import de.fivesec.cloud.core.dns.enums.RecordStatusEnum
import de.fivesec.cloud.core.dns.enums.RecordTypesEnum
import de.fivesec.cloud.core.dns.exceptions.NotFoundException
import de.fivesec.cloud.core.dns.mapping.asDnsRecordDto
import de.fivesec.cloud.core.dns.mapping.asDnsRecordEntity
import de.fivesec.cloud.core.dns.repository.DnsRecordRepository
import jakarta.transaction.Transactional
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.xbill.DNS.Type
import java.util.*

@Transactional
@Service
class DnsService(
    private val dnsRecordRepository: DnsRecordRepository,
    private val dnsUpdateClientComponent: DnsUpdateClientComponent
) {
    fun createRecord(record: DnsRecordRequest): DnsRecordEntity {

        LOG.atInfo().setMessage("create new record").addKeyValue("name", record.name)
            .addKeyValue("type", record.type).log()

        return when (record) {
            is ADnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addARecord(zone, name, ttl, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is AAAADnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addAAAARecord(zone, name, ttl, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is TXTDnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addTXTRecord(zone, name, ttl, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is CNameDnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addCNameRecord(zone, name, ttl, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is MXDnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addMXRecord(zone, name, ttl, priority!!, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is NSDnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addNSRecord(zone, name, ttl, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is PTRDnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addPTRRecord(zone, name, ttl, content)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }

            is SRVDnsRecordRequest -> dnsRecordRepository.save(record.asDnsRecordEntity()).apply {
                dnsUpdateClientComponent.addSRVRecord(zone, name, ttl, priority!!, weight!!, port!!, target!!)
                dnsRecordRepository.updateRecordStatus(RecordStatusEnum.SYNCHRONIZED, id)
            }
        }
    }

    fun updateRecord(id: UUID, updateRecord: DnsRecordRequest): DnsRecordEntity {
        val record = dnsRecordRepository.findByIdOrNull(id)
            ?: throw NotFoundException("record not found")

        when (updateRecord) {
            is ADnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(
                    zone = record.zone,
                    name = record.name,
                    Type.A
                ).apply {
                    dnsUpdateClientComponent.addARecord(
                        zone = updateRecord.zone,
                        name = updateRecord.name,
                        ttl = updateRecord.ttl,
                        address = updateRecord.content
                    )

                    return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                        status = RecordStatusEnum.SYNCHRONIZED
                    })
                }
            }

            is AAAADnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(
                    zone = record.zone,
                    name = record.name,
                    Type.AAAA
                ).apply {
                    dnsUpdateClientComponent.addAAAARecord(
                        zone = updateRecord.zone,
                        name = updateRecord.name,
                        ttl = updateRecord.ttl,
                        address = updateRecord.content
                    )

                    return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                        status = RecordStatusEnum.SYNCHRONIZED
                    })
                }
            }

            is CNameDnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(
                    zone = record.zone,
                    name = record.name,
                    Type.CNAME
                ).apply {
                    dnsUpdateClientComponent.addCNameRecord(
                        zone = updateRecord.zone,
                        name = updateRecord.name,
                        ttl = updateRecord.ttl,
                        content = updateRecord.content
                    )

                    return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                        status = RecordStatusEnum.SYNCHRONIZED
                    })
                }
            }

            is TXTDnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(
                    zone = record.zone,
                    name = record.name,
                    Type.TXT
                ).apply {
                    dnsUpdateClientComponent.addTXTRecord(
                        zone = updateRecord.zone,
                        name = updateRecord.name,
                        ttl = updateRecord.ttl,
                        content = updateRecord.content
                    )

                    return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                        status = RecordStatusEnum.SYNCHRONIZED
                    })
                }
            }

            is MXDnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.MX)
                dnsUpdateClientComponent.addMXRecord(
                    updateRecord.zone,
                    updateRecord.name,
                    updateRecord.ttl,
                    updateRecord.priority,
                    updateRecord.content
                )

                return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                    status = RecordStatusEnum.SYNCHRONIZED
                })
            }

            is NSDnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.NS)
                dnsUpdateClientComponent.addNSRecord(
                    updateRecord.zone,
                    updateRecord.name,
                    updateRecord.ttl,
                    updateRecord.content
                )

                return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                    status = RecordStatusEnum.SYNCHRONIZED
                })
            }

            is PTRDnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.PTR)
                dnsUpdateClientComponent.addPTRRecord(
                    updateRecord.zone,
                    updateRecord.name,
                    updateRecord.ttl,
                    updateRecord.content
                )

                return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                    status = RecordStatusEnum.SYNCHRONIZED
                })
            }

            is SRVDnsRecordRequest -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.SRV)
                dnsUpdateClientComponent.addSRVRecord(
                    updateRecord.zone,
                    updateRecord.name,
                    updateRecord.ttl,
                    updateRecord.priority,
                    updateRecord.weight,
                    updateRecord.port,
                    updateRecord.target
                )

                return dnsRecordRepository.save(updateRecord.asDnsRecordEntity().apply {
                    status = RecordStatusEnum.SYNCHRONIZED
                })
            }
        }
    }

    fun deleteRecord(id: UUID) {
        val record = dnsRecordRepository.findByIdAndStatus(id, RecordStatusEnum.SYNCHRONIZED)
            ?: throw NotFoundException("record not found")

        when (record.type) {

            RecordTypesEnum.A -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.A)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.AAAA -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.AAAA)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.CNAME -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.CNAME)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.TXT -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.TXT)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.MX -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.MX)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.NS -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.NS)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.PTR -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.PTR)
                dnsRecordRepository.deleteById(id)
            }

            RecordTypesEnum.SRV -> {
                dnsUpdateClientComponent.deleteRecord(record.zone, record.name, Type.SRV)
                dnsRecordRepository.deleteById(id)
            }
        }
    }

    fun getRecord(id: UUID): DnsRecordDto {
        return dnsRecordRepository.findByIdOrNull(id)?.asDnsRecordDto() ?: throw NotFoundException("record not found")
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(DnsService::class.java)
    }
}