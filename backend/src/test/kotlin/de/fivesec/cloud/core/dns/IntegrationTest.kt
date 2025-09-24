package de.fivesec.cloud.core.dns

import com.fasterxml.jackson.databind.ObjectMapper
import de.fivesec.cloud.core.dns.configuration.TestContainersBindConfiguration
import jakarta.annotation.PostConstruct
import jakarta.persistence.EntityManager
import jakarta.persistence.Table
import org.junit.jupiter.api.BeforeEach
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
abstract class IntegrationTest {

    companion object {
        private val bindContainer = TestContainersBindConfiguration.bindContainer

        @JvmStatic
        @DynamicPropertySource
        fun registerDnsProperties(registry: DynamicPropertyRegistry) {
            registry.add("fvsc.dns.dns-server-address") { bindContainer.host }
            registry.add("fvsc.dns.port") { 15553 }
            registry.add("fvsc.dns.dns-key") { "XsZV872j4qJ7O8b8jcpMurk28dvonheNvij1HoIdlp4=" }
            registry.add("fvsc.dns.dns-key-name") { "ddns-key" }
        }
    }

    val LOG: Logger = LoggerFactory.getLogger(this::class.java)

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var transactionManager: PlatformTransactionManager
    private lateinit var transactionTemplate: TransactionTemplate
    private lateinit var tables: List<String>

    @Value("\${fvsc.dns.api-key}")
    var apiKey: String? = null

    @PostConstruct
    fun resolveTables() {
        tables =
            entityManager.metamodel.entities
                .filter { entityType ->
                    entityType.javaType.annotations.find { it is Table } != null
                }
                .map { entityType -> entityType.javaType.annotations.find { it is Table } as Table }
                .map { it.name }
        LOG.info("Tables: $tables")
    }

    @BeforeEach
    fun resetDatabase() {
        pruneData()
    }

    private fun pruneData() {
        transactionTemplate = TransactionTemplate(transactionManager)
        transactionTemplate.execute {
            for (table in tables) {
                val sanitizedTableName = table.replace("`", "")
                val sqlString = "TRUNCATE TABLE public.\"$sanitizedTableName\" CASCADE"
                entityManager.createNativeQuery(sqlString).executeUpdate()
            }
        }
    }
}
