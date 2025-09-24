package de.fivesec.cloud.core.dns.enums

enum class RecordTypesEnum(val value: String) {
    A("A"),
    AAAA("AAAA"),
    CNAME("CNAME"),
    TXT("TXT"),
    MX("MX"),
    NS("NS"),
    PTR("PTR"),
    SRV("SRV")
}

