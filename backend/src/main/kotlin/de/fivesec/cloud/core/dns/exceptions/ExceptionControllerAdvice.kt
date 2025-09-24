package de.fivesec.cloud.core.dns.exceptions

import com.fasterxml.jackson.databind.exc.InvalidFormatException
import com.fasterxml.jackson.databind.exc.MismatchedInputException
import de.fivesec.cloud.core.dns.exceptions.ErrorConstants.Companion.ILLEGAL_ARGUMENT
import de.fivesec.cloud.core.dns.exceptions.ErrorConstants.Companion.NOT_FOUND
import de.fivesec.cloud.core.dns.exceptions.ErrorConstants.Companion.UNEXPECTED_ERROR
import de.fivesec.cloud.core.dns.exceptions.ErrorConstants.Companion.UNSUPPORTED_CONTENT_TYPE
import de.fivesec.cloud.core.dns.exceptions.ErrorConstants.Companion.VALIDATION_ERROR
import jakarta.validation.ConstraintViolation
import jakarta.validation.ConstraintViolationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.server.MissingRequestValueException
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.NoHandlerFoundException

@ControllerAdvice
class ExceptionControllerAdvice {

    @ExceptionHandler(BindException::class)
    fun handleBindException(exception: BindException): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.EXPECTATION_FAILED
        val error = ErrorMessageDto.ofOne(status, status.name, exception.message)
        return ResponseEntity(error, status)
    }

    @ExceptionHandler(AlreadyExistsException::class)
    fun handleAlreadyExitsException(): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.BAD_REQUEST
        val error = ErrorMessageDto.ofOne(status, status.name, "Resource already exists")
        return ResponseEntity(error, status)
    }


    @ExceptionHandler
    fun handleNotFoundException(ex: NotFoundException): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.NOT_FOUND
        val error =
            ErrorMessageDto.ofOne(
                status,
                NOT_FOUND,
                ex.message,
            )
        return ResponseEntity(error, status)
    }

    @ExceptionHandler
    fun handleValidationErrorException(
        ex: ValidationErrorException
    ): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.BAD_REQUEST
        val error = ErrorMessageDto.ofOne(status, VALIDATION_ERROR, ex.message)

        LOG.atError().setCause(ex).log("handleValidationErrorException")
        return ResponseEntity(error, status)
    }

    @ExceptionHandler
    fun handleResponseStatusException(
        ex: ResponseStatusException
    ): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.valueOf(ex.statusCode.value())
        val error = ErrorMessageDto.ofOne(status, status.name, ex.reason)
        return ResponseEntity(error, status)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(
        ex: MethodArgumentNotValidException
    ): ResponseEntity<ErrorMessageDto> {

        LOG.atError().setCause(ex).log("methodArgumentValidation")

        val status = HttpStatus.BAD_REQUEST
        val errors: MutableList<ErrorDetailDto> =
            ex.bindingResult.fieldErrors
                .map { ErrorDetailDto(VALIDATION_ERROR, it.defaultMessage, it.field) }
                .toSet()
                .toMutableList()

        errors +=
            ex.bindingResult.globalErrors
                .map { ErrorDetailDto(VALIDATION_ERROR, it.defaultMessage) }
                .toSet()
                .toList()

        val error = ErrorMessageDto.of(status, errors)

        return ResponseEntity(error, status)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    protected fun handleIllegalArgumentException(
        ex: IllegalArgumentException
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("IllegalArgumentException")

        val status = HttpStatus.BAD_REQUEST
        val error =
            ErrorMessageDto.ofOne(
                status,
                ILLEGAL_ARGUMENT,
                ex.message,
            )

        return ResponseEntity(error, status)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    protected fun handleHttpMessageNotReadableException(
        ex: HttpMessageNotReadableException,
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("httpMessageNotReadable")
        val status = HttpStatus.BAD_REQUEST

        val error = ErrorMessageDto.of(status, getErrorDetail(ex))

        return ResponseEntity(error, status)
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    protected fun handleHttpMediaTypeNotSupportedException(
        ex: HttpMediaTypeNotSupportedException,
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("httpMediaTypeNotSupported")

        val status = HttpStatus.BAD_REQUEST

        val error =
            ErrorMessageDto.ofOne(
                status,
                UNSUPPORTED_CONTENT_TYPE,
                "Content type '${ex.contentType ?: ""}' is not supported"
            )

        return ResponseEntity(error, status)
    }

    @ExceptionHandler(MissingServletRequestPartException::class)
    protected fun handleMissingServletRequestPartException(
        ex: MissingServletRequestPartException,
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("missingServletRequestPart")
        val status = HttpStatus.BAD_REQUEST

        val error =
            ErrorMessageDto.ofOne(
                status, VALIDATION_ERROR, "Request part '${ex.requestPartName}' is missing"
            )

        return ResponseEntity(error, status)
    }

    private fun getErrorDetail(ex: HttpMessageNotReadableException): ErrorDetailDto {
        val errorType = VALIDATION_ERROR
        val errorDetailDto =
            when (ex.mostSpecificCause.javaClass) {
                InvalidFormatException::class.java -> {
                    val invalidFormatException = ex.mostSpecificCause as InvalidFormatException
                    val field = invalidFormatException.path.joinToString(".") { it.fieldName }
                    val message = "Unexpected value: '${invalidFormatException.value}'"
                    if (field.isNotBlank()) ErrorDetailDto(errorType, message, field) else null
                }

                MismatchedInputException::class.java -> {
                    val missingKotlinParameterException =
                        ex.mostSpecificCause as MismatchedInputException
                    val field =
                        missingKotlinParameterException.path.joinToString(".") { it.fieldName }
                    val message = "Missing or invalid value"
                    if (field.isNotBlank()) ErrorDetailDto(errorType, message, field) else null
                }

                MismatchedInputException::class.java -> {
                    val missingKotlinParameterException =
                        ex.mostSpecificCause as MismatchedInputException
                    val field =
                        missingKotlinParameterException.path.joinToString(".") { it.fieldName }
                    val message = "Missing or invalid value"
                    if (field.isNotBlank()) ErrorDetailDto(errorType, message, field) else null
                }

                else -> null
            }
        return errorDetailDto
            ?: ErrorDetailDto(errorType, "Request body is missing or has an invalid format.")
    }

    @ExceptionHandler(ConstraintViolationException::class)
    protected fun handleConstraintViolationException(
        ex: ConstraintViolationException,
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("constraintViolation")
        val status = HttpStatus.BAD_REQUEST

        val error = ErrorMessageDto.of(status, mapConstraintViolations(ex.constraintViolations))

        return ResponseEntity(error, status)
    }

    private fun mapConstraintViolations(
        constraintViolations: Set<ConstraintViolation<*>>
    ): List<ErrorDetailDto> {
        return constraintViolations.map {
            ErrorDetailDto(VALIDATION_ERROR, it.message, it.propertyPath.last().toString())
        }
    }

    @ExceptionHandler(MissingRequestValueException::class)
    fun handleMissingRequestValue(
        ex: MissingRequestValueException,
        request: WebRequest?
    ): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.BAD_REQUEST
        val error = ErrorMessageDto.ofOne(status, VALIDATION_ERROR, ex.message)
        return ResponseEntity(error, status)
    }

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingServletRequestParameter(
        ex: MissingServletRequestParameterException,
        request: WebRequest?
    ): ResponseEntity<ErrorMessageDto> {
        val status = HttpStatus.BAD_REQUEST
        val error =
            ErrorMessageDto.ofOne(
                status,
                VALIDATION_ERROR,
                "Invalid request parameter value for '${ex.parameterName}'"
            )
        return ResponseEntity(error, status)
    }

    @ExceptionHandler(NoHandlerFoundException::class)
    protected fun handleNoHandlerFoundException(
        ex: NoHandlerFoundException,
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("noHandlerFound")
        val status = HttpStatus.NOT_FOUND
        val error = ErrorMessageDto.of(status)
        return ResponseEntity(error, status)
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    protected fun handleMethodArgumentTypeMismatchException(
        ex: MethodArgumentTypeMismatchException,
    ): ResponseEntity<ErrorMessageDto> {
        LOG.atError().setCause(ex).log("methodArgumentNotValid")
        val status = HttpStatus.BAD_REQUEST
        val error =
            ErrorMessageDto.of(
                status, ErrorDetailDto(VALIDATION_ERROR, ex.message, ex.propertyName)
            )
        return ResponseEntity(error, status)
    }


    @Order(Ordered.LOWEST_PRECEDENCE)
    @ExceptionHandler(Exception::class)
    protected fun handleGeneralException(
        ex: Exception,
        request: WebRequest?
    ): ResponseEntity<ErrorMessageDto> {
        LOG.error(
            ex.toString()
        )
        val status = HttpStatus.INTERNAL_SERVER_ERROR

        val error =
            ErrorMessageDto.ofOne(status, UNEXPECTED_ERROR, "An unexpected error has occurred.")
        return ResponseEntity(error, status)
    }

    companion object {
        val LOG: Logger = LoggerFactory.getLogger(ExceptionControllerAdvice::class.java)
    }
}
