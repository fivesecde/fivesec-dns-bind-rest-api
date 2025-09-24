package de.fivesec.cloud.core.dns.authentication

import jakarta.servlet.http.HttpServletRequest
import org.springframework.security.core.Authentication

interface IAuthenticator {
    fun authenticate(request: HttpServletRequest): Authentication?
}