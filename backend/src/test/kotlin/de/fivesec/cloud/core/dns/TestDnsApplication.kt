package de.fivesec.cloud.core.dns

import de.fivesec.cloud.core.dns.configuration.TestContainersBindConfiguration
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles


@SpringBootTest
@ActiveProfiles("test")
class TestDnsApplication {


    @Test
    fun contextLoads() {
        assertTrue(TestContainersBindConfiguration.bindContainer.isRunning)
    }

}
