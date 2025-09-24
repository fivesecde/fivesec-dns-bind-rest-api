package de.fivesec.cloud.core.dns.configuration

import jakarta.validation.Valid
import org.flywaydb.core.Flyway
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "flyway.strategy")
@Validated
data class FlywayStrategyConfiguration(
    @field:Valid val migrate: Boolean = true,
    @field:Valid val repair: Boolean = false
)

@Configuration
class FlywayMigrationConfiguration {

    @Bean
    fun flywayMigrationStrategy(
        flywayStrategyConfiguration: FlywayStrategyConfiguration
    ): FlywayMigrationStrategy? {
        return FlywayMigrationStrategy { flyway: Flyway? ->
            LOG.atInfo().log("Flyway migration strategy: flyway=$flyway")
            try {
                if (flywayStrategyConfiguration.repair) {
                    LOG.atWarn().log("Flyway migration strategy: repair")
                    flyway?.repair()
                }
                if (flywayStrategyConfiguration.migrate) {
                    LOG.atInfo().log("Flyway migration strategy: migrate")
                    flyway?.migrate()
                }
            } catch (e: Exception) {
                LOG.atError().log("Flyway migration strategy: ", e)
            }
        }
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(this::class.java)
    }
}
