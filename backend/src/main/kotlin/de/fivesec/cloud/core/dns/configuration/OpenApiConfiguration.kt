package de.fivesec.cloud.core.dns.configuration

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.extensions.Extension
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty
import io.swagger.v3.oas.annotations.info.Info
import io.swagger.v3.oas.annotations.security.SecurityScheme
import org.springframework.context.annotation.Configuration

@Configuration
@OpenAPIDefinition(
    info =
        Info(
            title = "FIVESEC BIND DNS API",
            version = "1.0",
        ),
    extensions =
        [
            Extension(
                name = "x-gateway",
                properties = [ExtensionProperty(name = "mountpoint", value = "fvsc")]
            )]
)
@SecurityScheme(
    name = "x-api-key", type = SecuritySchemeType.APIKEY, scheme = "apikey"
)
class OpenApiConfiguration