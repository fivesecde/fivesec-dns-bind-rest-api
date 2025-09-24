package de.fivesec.cloud.core.dns.utils

import de.fivesec.cloud.core.dns.dto.DefaultEntityDto
import org.assertj.core.api.Assertions.assertThat
import org.xbill.DNS.Lookup
import org.xbill.DNS.Record
import org.xbill.DNS.SimpleResolver


fun assertDefaultEntityAttributesWithinDto(dto: DefaultEntityDto) {
    assertThat(dto.id).isNotNull()
    assertThat(dto.createdAt).isNotNull()
    assertThat(dto.createdBy).isNotNull()
    assertThat(dto.lastUpdatedBy).isNotNull()
    assertThat(dto.lastUpdatedAt).isNotNull()
}

fun assertDefaultDNSLookUpResult(lookup: Lookup): Array<Record> {
    val records = lookup.run()
    assertThat(records).isNotNull
    assertThat(records).isNotEmpty

    return records
}

fun assertDefaultEmptyDNSLookUpResult(lookup: Lookup) {
    val records = lookup.run()
    assertThat(records).isNull()
}

fun getDefaultDnsResolver(dnsHost: String, dnsPort: Int): SimpleResolver {
    return SimpleResolver(dnsHost).apply {
        port = dnsPort
        tcp = true

    }
}