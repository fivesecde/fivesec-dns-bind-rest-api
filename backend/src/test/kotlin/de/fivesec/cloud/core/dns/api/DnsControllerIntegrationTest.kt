package de.fivesec.cloud.core.dns.api

import com.fasterxml.jackson.module.kotlin.readValue
import de.fivesec.cloud.core.dns.IntegrationTest
import de.fivesec.cloud.core.dns.configuration.TestContainersBindConfiguration
import de.fivesec.cloud.core.dns.dto.*
import de.fivesec.cloud.core.dns.utils.assertDefaultDNSLookUpResult
import de.fivesec.cloud.core.dns.utils.assertDefaultEmptyDNSLookUpResult
import de.fivesec.cloud.core.dns.utils.assertDefaultEntityAttributesWithinDto
import de.fivesec.cloud.core.dns.utils.getDefaultDnsResolver
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.xbill.DNS.Lookup
import org.xbill.DNS.Type

@Import(TestContainersBindConfiguration::class)
class DnsControllerIntegrationTest(
    @param:Autowired private val dnsHost: String,
    @param:Autowired private val dnsPort: Int,
) : IntegrationTest() {

    private lateinit var crudOperationIntegrationTestHelper: CrudOperationIntegrationTestHelper

    @BeforeEach
    fun setup() {
        crudOperationIntegrationTestHelper = CrudOperationIntegrationTestHelper(objectMapper, mockMvc, apiKey)
    }

    /************************************************
     * CREATE TEST
     ***********************************************/
    @Test
    fun `#DnsController - should create A record`() {

        val aRecordRequest = ADnsRecordRequest(
            content = "192.168.0.150",
            name = "app.home.lab",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(aRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(aRecordRequest.type)
        assertThat(response.content).isEqualTo(aRecordRequest.content)
        assertThat(response.name).isEqualTo(aRecordRequest.name)
        assertThat(response.zone).isEqualTo(aRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(aRecordRequest.ttl)


        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("app.home.lab", Type.A).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("192.168.0.150")

    }

    @Test
    fun `#DnsController - should create AAAA record`() {

        val aaaaRecordRequest = AAAADnsRecordRequest(
            content = "fd12:3456:789a:1::1",
            name = "app2.home.lab",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(aaaaRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(aaaaRecordRequest.type)
        assertThat(response.content).isEqualTo(aaaaRecordRequest.content)
        assertThat(response.name).isEqualTo(aaaaRecordRequest.name)
        assertThat(response.zone).isEqualTo(aaaaRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(aaaaRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("app2.home.lab", Type.AAAA).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("fd12:3456:789a:1:0:0:0:1")
    }

    @Test
    fun `#DnsController - should create TXT record`() {

        val txtRecordRequest = TXTDnsRecordRequest(
            content = "\"v=spf1 include:_spf.example.net\" \" -all\"",
            name = "google-verification",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(txtRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(txtRecordRequest.type)
        assertThat(response.content).isEqualTo(txtRecordRequest.content)
        assertThat(response.name).isEqualTo(txtRecordRequest.name)
        assertThat(response.zone).isEqualTo(txtRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(txtRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("google-verification.home.lab", Type.TXT).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).contains("spf1 include:_spf.example.net")
    }

    @Test
    fun `#DnsController - should create CNAME record`() {

        val cnameRecordRequest = CNameDnsRecordRequest(
            content = "www.app2.home.lab",
            name = "alias.home.lab",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(cnameRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)


        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(cnameRecordRequest.type)
        assertThat(response.content).isEqualTo(cnameRecordRequest.content)
        assertThat(response.name).isEqualTo(cnameRecordRequest.name)
        assertThat(response.zone).isEqualTo(cnameRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(cnameRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("alias.home.lab", Type.CNAME).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("www.app2.home.lab.")
    }

    @Test
    fun `#DnsController - should create MX record`() {

        val aRecordRequest = ADnsRecordRequest(
            content = "192.168.0.250",
            name = "mail.home.lab",
            zone = "home.lab",
            ttl = 600
        )
        crudOperationIntegrationTestHelper.createRecord(aRecordRequest, 201)
        Thread.sleep(1000)

        val mxRecordRequest = MXDnsRecordRequest(
            priority = 10,
            content = "mail.home.lab",
            name = "home.lab",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(mxRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(mxRecordRequest.type)
        assertThat(response.content).isEqualTo(mxRecordRequest.content)
        assertThat(response.priority).isEqualTo(mxRecordRequest.priority)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("home.lab", Type.MX).apply { setResolver(resolver) }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).contains("10 mail.home.lab.")
    }

    @Test
    fun `#DnsController - should create NS record`() {
        val nsRecordRequest = NSDnsRecordRequest(
            content = "ns1.home.lab",
            name = "home.lab",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(nsRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(nsRecordRequest.type)
        assertThat(response.content).isEqualTo(nsRecordRequest.content)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("home.lab", Type.NS).apply { setResolver(resolver) }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("ns1.home.lab.")
    }

    @Test
    fun `#DnsController - should create SRV record`() {
        val srvRecordRequest = SRVDnsRecordRequest(
            priority = 1,
            weight = 5,
            port = 8080,
            target = "srv.home.lab",
            name = "_sip._tcp.home.lab",
            zone = "home.lab",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(srvRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(srvRecordRequest.type)
        assertThat(response.priority).isEqualTo(srvRecordRequest.priority)
        assertThat(response.port).isEqualTo(srvRecordRequest.port)
        assertThat(response.target).isEqualTo(srvRecordRequest.target)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("_sip._tcp.home.lab", Type.SRV).apply { setResolver(resolver) }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).contains("1 5 8080 srv.home.lab.")
    }

    @Test
    fun `#DnsController - should create PTR record`() {
        val ptrRecordRequest = PTRDnsRecordRequest(
            content = "host.home.lab",
            name = "150.0.168.192.in-addr.arpa",
            zone = "0.168.192.in-addr.arpa",
            ttl = 600
        )

        val result = crudOperationIntegrationTestHelper.createRecord(ptrRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(ptrRecordRequest.type)
        assertThat(response.content).isEqualTo(ptrRecordRequest.content)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        val lookup = Lookup("150.0.168.192.in-addr.arpa", Type.PTR).apply { setResolver(resolver) }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("host.home.lab.")
    }

    /************************************************
     * UPDATE TEST
     ***********************************************/
    @Test
    fun `#DnsController - should update A record`() {

        val aRecordRequest = ADnsRecordRequest(
            content = "192.168.0.150",
            name = "update-a.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(aRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(aRecordRequest.type)
        assertThat(response.content).isEqualTo(aRecordRequest.content)
        assertThat(response.name).isEqualTo(aRecordRequest.name)
        assertThat(response.zone).isEqualTo(aRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(aRecordRequest.ttl)


        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("update-a.home.lab", Type.A).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("192.168.0.150")

        val updateARecordRequest = ADnsRecordRequest(
            content = "192.168.0.151",
            name = "update-a.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        crudOperationIntegrationTestHelper.updateRecord(response.id, updateARecordRequest, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)

        // give some time to clear cache and ttl
        Thread.sleep(3000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("update-a.home.lab", Type.A).apply {
            setResolver(resolver)
        }

        val updatedRecords = assertDefaultDNSLookUpResult(lookup)
        assertThat(updatedRecords[0].rdataToString()).isEqualTo("192.168.0.151")
    }

    @Test
    fun `#DnsController - should update AAAA record`() {

        val aRecordRequest = AAAADnsRecordRequest(
            content = "fe14:3456:789a:1::1",
            name = "update-aaaa.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(aRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(aRecordRequest.type)
        assertThat(response.content).isEqualTo(aRecordRequest.content)
        assertThat(response.name).isEqualTo(aRecordRequest.name)
        assertThat(response.zone).isEqualTo(aRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(aRecordRequest.ttl)


        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("update-aaaa.home.lab", Type.AAAA).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("fe14:3456:789a:1:0:0:0:1")

        val updateAAAARecordRequest = AAAADnsRecordRequest(
            content = "fe16:3456:789a:1:0:0:0:1",
            name = "update-aaaa.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        crudOperationIntegrationTestHelper.updateRecord(response.id, updateAAAARecordRequest, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)

        // give some time to clear cache and ttl
        Thread.sleep(3000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("update-aaaa.home.lab", Type.AAAA).apply {
            setResolver(resolver)
        }

        val updatedRecords = assertDefaultDNSLookUpResult(lookup)
        assertThat(updatedRecords[0].rdataToString()).isEqualTo("fe16:3456:789a:1:0:0:0:1")
    }

    @Test
    fun `#DnsController - should UPDATE TXT record`() {

        val txtRecordRequest = TXTDnsRecordRequest(
            content = "\"v=spf1 include:_spf.example.net\" \" -all\"",
            name = "ms-verification",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(txtRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(txtRecordRequest.type)
        assertThat(response.content).isEqualTo(txtRecordRequest.content)
        assertThat(response.name).isEqualTo(txtRecordRequest.name)
        assertThat(response.zone).isEqualTo(txtRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(txtRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("ms-verification.home.lab", Type.TXT).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).contains("spf1 include:_spf.example.net")

        val updateTXTRecordRequest = TXTDnsRecordRequest(
            content = "\"v=spf1 include:_spf.changed.io\" \" -all\"",
            name = "ms-verification",
            zone = "home.lab",
            ttl = 1
        )

        crudOperationIntegrationTestHelper.updateRecord(response.id, updateTXTRecordRequest, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)

        // give some time to clear cache and ttl
        Thread.sleep(3000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("ms-verification.home.lab", Type.TXT).apply {
            setResolver(resolver)
        }
        val updatedRecords = assertDefaultDNSLookUpResult(lookup)
        assertThat(updatedRecords[0].rdataToString()).contains("spf1 include:_spf.changed.io")
    }

    @Test
    fun `#DnsController - should update CNAME record`() {

        val cnameRecordRequest = CNameDnsRecordRequest(
            content = "www.app100.home.lab",
            name = "app100.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(cnameRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)


        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(cnameRecordRequest.type)
        assertThat(response.content).isEqualTo(cnameRecordRequest.content)
        assertThat(response.name).isEqualTo(cnameRecordRequest.name)
        assertThat(response.zone).isEqualTo(cnameRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(cnameRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("app100.home.lab", Type.CNAME).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("www.app100.home.lab.")

        val updateCNAMERecord = CNameDnsRecordRequest(
            content = "www.app200.home.lab",
            name = "app100.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        crudOperationIntegrationTestHelper.updateRecord(response.id, updateCNAMERecord, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)

        // give some time to clear cache and ttl
        Thread.sleep(3000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("app100.home.lab", Type.CNAME).apply {
            setResolver(resolver)
        }
        val updatedRecords = assertDefaultDNSLookUpResult(lookup)
        assertThat(updatedRecords[0].rdataToString()).isEqualTo("www.app200.home.lab.")
    }

    /************************************************
     * DELETE TEST
     ***********************************************/
    @Test
    fun `#DnsController - should delete A record`() {

        val aRecordRequest = ADnsRecordRequest(
            content = "192.168.0.150",
            name = "foo.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(aRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(aRecordRequest.type)
        assertThat(response.content).isEqualTo(aRecordRequest.content)
        assertThat(response.name).isEqualTo(aRecordRequest.name)
        assertThat(response.zone).isEqualTo(aRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(aRecordRequest.ttl)


        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("foo.home.lab", Type.A).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("192.168.0.150")

        crudOperationIntegrationTestHelper.deleteRecord(response.id, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 404)

        // give some time to clear cache and ttl
        Thread.sleep(5000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("foo.home.lab", Type.A).apply {
            setResolver(resolver)
        }
        assertDefaultEmptyDNSLookUpResult(lookup)
    }

    @Test
    fun `#DnsController - should delete AAAA record`() {

        val aRecordRequest = AAAADnsRecordRequest(
            content = "fe14:3456:789a:1::1",
            name = "app3.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(aRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(aRecordRequest.type)
        assertThat(response.content).isEqualTo(aRecordRequest.content)
        assertThat(response.name).isEqualTo(aRecordRequest.name)
        assertThat(response.zone).isEqualTo(aRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(aRecordRequest.ttl)


        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("app3.home.lab", Type.AAAA).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("fe14:3456:789a:1:0:0:0:1")

        crudOperationIntegrationTestHelper.deleteRecord(response.id, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 404)

        // give some time to clear cache and ttl
        Thread.sleep(5000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("app3.home.lab", Type.AAAA).apply {
            setResolver(resolver)
        }
        assertDefaultEmptyDNSLookUpResult(lookup)
    }

    @Test
    fun `#DnsController - should delete TXT record`() {

        val txtRecordRequest = TXTDnsRecordRequest(
            content = "\"v=spf1 include:_spf.example.net\" \" -all\"",
            name = "ms-verification",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(txtRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)

        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(txtRecordRequest.type)
        assertThat(response.content).isEqualTo(txtRecordRequest.content)
        assertThat(response.name).isEqualTo(txtRecordRequest.name)
        assertThat(response.zone).isEqualTo(txtRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(txtRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("ms-verification.home.lab", Type.TXT).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).contains("spf1 include:_spf.example.net")

        crudOperationIntegrationTestHelper.deleteRecord(response.id, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 404)

        // give some time to clear cache and ttl
        Thread.sleep(5000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("ms-verification.home.lab", Type.TXT).apply {
            setResolver(resolver)
        }
        assertDefaultEmptyDNSLookUpResult(lookup)
    }

    @Test
    fun `#DnsController - should delete CNAME record`() {

        val cnameRecordRequest = CNameDnsRecordRequest(
            content = "www.app42.home.lab",
            name = "alias2.home.lab",
            zone = "home.lab",
            ttl = 1
        )

        val result = crudOperationIntegrationTestHelper.createRecord(cnameRecordRequest, 201)
        val response = objectMapper.readValue<DnsRecordDto>(result.response.contentAsString)


        assertDefaultEntityAttributesWithinDto(response)
        assertThat(response.type.name).isEqualTo(cnameRecordRequest.type)
        assertThat(response.content).isEqualTo(cnameRecordRequest.content)
        assertThat(response.name).isEqualTo(cnameRecordRequest.name)
        assertThat(response.zone).isEqualTo(cnameRecordRequest.zone)
        assertThat(response.ttl).isEqualTo(cnameRecordRequest.ttl)

        crudOperationIntegrationTestHelper.verifyRecord(response.id, 200)
        Thread.sleep(1000)

        val resolver = getDefaultDnsResolver(dnsHost, dnsPort)
        var lookup = Lookup("alias2.home.lab", Type.CNAME).apply {
            setResolver(resolver)
        }

        val records = assertDefaultDNSLookUpResult(lookup)
        assertThat(records[0].rdataToString()).isEqualTo("www.app42.home.lab.")

        crudOperationIntegrationTestHelper.deleteRecord(response.id, 200)
        crudOperationIntegrationTestHelper.verifyRecord(response.id, 404)

        // give some time to clear cache and ttl
        Thread.sleep(5000)
        Lookup.setDefaultCache(org.xbill.DNS.Cache(), org.xbill.DNS.DClass.IN)

        lookup = Lookup("alias2.home.lab", Type.CNAME).apply {
            setResolver(resolver)
        }
        assertDefaultEmptyDNSLookUpResult(lookup)
    }
}