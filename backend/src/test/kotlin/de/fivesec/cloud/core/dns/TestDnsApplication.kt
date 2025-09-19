package de.fivesec.cloud.core.dns

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<DnsApplication>().with(TestcontainersConfiguration::class).run(*args)
}
