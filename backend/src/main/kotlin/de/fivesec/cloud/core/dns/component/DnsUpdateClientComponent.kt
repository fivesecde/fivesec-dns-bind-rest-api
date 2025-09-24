package de.fivesec.cloud.core.dns.component

import de.fivesec.cloud.core.dns.configuration.FvscDnsConfiguration
import de.fivesec.cloud.core.dns.exceptions.BindException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.xbill.DNS.*

@Component
class DnsUpdateClientComponent(
    private val fvscDnsConfiguration: FvscDnsConfiguration,
) {

    fun addARecord(zone: String, name: String, ttl: Long, address: String) {
        val update = Update(zoneName(zone))


        update.add(
            ARecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                Address.getByAddress(address)
            )
        )
        sendUpdate(update)
    }

    fun addAAAARecord(zone: String, name: String, ttl: Long, address: String) {
        val update = Update(zoneName(zone))

        update.add(
            AAAARecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                Address.getByAddress(address)
            )
        )
        sendUpdate(update)
    }

    fun addTXTRecord(zone: String, name: String, ttl: Long, content: String) {
        val update = Update(zoneName(zone))

        update.add(
            TXTRecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                content
            )
        )
        sendUpdate(update)
    }

    fun addCNameRecord(zone: String, name: String, ttl: Long, content: String) {
        val update = Update(zoneName(zone))

        update.add(
            CNAMERecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                Name.fromString(content, Name.root),
            )
        )

        sendUpdate(update)
    }

    fun addSRVRecord(zone: String, name: String, ttl: Long, priority: Int, weight: Int, port: Int, target: String) {
        val update = Update(zoneName(zone))

        update.add(
            SRVRecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                priority,
                weight,
                port,
                Name.fromString(target, Name.root)
            )
        )
        sendUpdate(update)
    }

    fun addNSRecord(zone: String, name: String, ttl: Long, content: String) {
        val update = Update(zoneName(zone))

        update.add(
            NSRecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                Name.fromString(content, Name.root)
            )
        )
        sendUpdate(update)
    }

    fun addMXRecord(zone: String, name: String, ttl: Long, priority: Int, content: String) {
        val update = Update(zoneName(zone))

        update.add(
            MXRecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                priority,
                Name.fromString(content, Name.root)
            )
        )
        sendUpdate(update)
    }

    fun addPTRRecord(zone: String, name: String, ttl: Long, content: String) {
        val update = Update(zoneName(zone))

        update.add(
            PTRRecord(
                fqdn(name, zone),
                DClass.IN,
                ttl,
                Name.fromString(content, Name.root)
            )
        )
        sendUpdate(update)
    }

    fun deleteRecord(zone: String, name: String, type: Int) {

        LOG.atInfo().setMessage("delete record").addKeyValue("zone", zone).addKeyValue("type", type)
            .addKeyValue("name", name).log()

        val update = Update(zoneName(zone))
        update.delete(fqdn(name, zone), type)
        sendUpdate(update)
    }


    private fun sendUpdate(update: Update) {
        try {

            LOG.atInfo().setMessage("resolve dns server").addKeyValue("server", fvscDnsConfiguration.dnsServerAddress)
                .addKeyValue("port", fvscDnsConfiguration.port).log()

            val resolver = SimpleResolver(fvscDnsConfiguration.dnsServerAddress)
            resolver.port = fvscDnsConfiguration.port
            resolver.tcp = false
            resolver.tsigKey = TSIG(TSIG.HMAC_SHA256, fvscDnsConfiguration.dnsKeyName, fvscDnsConfiguration.dnsKey)

            val response = resolver.send(update)

            LOG.atInfo().setMessage("got response from dns server")
                .addKeyValue("header", response.header)
                .addKeyValue("opcode", response.header.rcode)
                .addKeyValue("server", fvscDnsConfiguration.dnsServerAddress)
                .addKeyValue("port", fvscDnsConfiguration.port).log()

            if (response.header.rcode != Rcode.NOERROR) {
                throw BindException(
                    message = "Bind response: ${response.header}"
                )
            }

        } catch (e: Exception) {
            LOG.atError().setCause(e).setMessage("Error while sending update").log()
            throw e
        }
    }

    private fun fqdn(name: String, zone: String): Name {
        val fq = if (name.endsWith(zone)) name else "$name.$zone"
        return Name.fromString(fq, Name.root)
    }

    private fun zoneName(zone: String): Name =
        Name.fromString(zone, Name.root)

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(DnsUpdateClientComponent::class.java)
    }
}