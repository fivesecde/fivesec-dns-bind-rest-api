package de.fivesec.cloud.core.dns.exceptions


import de.fivesec.cloud.core.dns.utils.InstantUtil
import org.springframework.http.HttpStatus
import java.time.Instant

data class ErrorMessageDto(
    val status: HttpStatus,
    val code: Int,
    val timestamp: Instant,
    val errors: List<ErrorDetailDto>
) {
    companion object {
        @JvmStatic
        fun ofOne(
            status: HttpStatus,
            type: String,
            message: String? = null,
            field: String? = null
        ): ErrorMessageDto {
            return of(status, ErrorDetailDto(type, message, field))
        }

        @JvmStatic
        fun of(status: HttpStatus, vararg errors: ErrorDetailDto): ErrorMessageDto {
            return of(status, errors.toList())
        }

        @JvmStatic
        fun of(status: HttpStatus, errors: List<ErrorDetailDto>): ErrorMessageDto {
            return ErrorMessageDto(status, status.value(), InstantUtil.now(), errors)
        }
    }
}

data class ErrorDetailDto(
    val type: String,
    val message: String? = null,
    val field: String? = null
)
