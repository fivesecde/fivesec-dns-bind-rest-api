package de.fivesec.cloud.core.dns.authentication

import de.fivesec.cloud.core.dns.configuration.FvscDnsConfiguration
import jakarta.servlet.http.HttpServletRequest
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(name = ["fvsc.dns.authentication-strategy"], havingValue = "api-key")
class ApiKeyAuthenticator(
    private val fvscDnsConfiguration: FvscDnsConfiguration
) : IAuthenticator {
    override fun authenticate(request: HttpServletRequest): Authentication? {
        val apiKey = request.getHeader("X-API-KEY")
            ?: request.getParameter("apiKey")

        return if (apiKey == fvscDnsConfiguration.apiKey) {
            UsernamePasswordAuthenticationToken("api-user", null, emptyList())
        } else {
            null
        }
    }
}