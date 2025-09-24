package de.fivesec.cloud.core.dns.controller

import de.fivesec.cloud.core.dns.dto.DnsRecordDto
import de.fivesec.cloud.core.dns.dto.DnsRecordRequest
import de.fivesec.cloud.core.dns.exceptions.ErrorMessageDto
import de.fivesec.cloud.core.dns.mapping.asDnsRecordDto
import de.fivesec.cloud.core.dns.service.DnsService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/v1/dns")
@Tag(name = "DNS")
class DnsController(
    private val dnsService: DnsService
) {

    @Operation(
        summary = "Create a new DNS record",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "201",
            description = "Record created"
        ),
        ApiResponse(
            responseCode = "400",
            description = "Invalid parameter of request",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "417",
            description = "Error during dns update operation against bind",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    fun createRecord(
        @Valid
        @RequestBody record: DnsRecordRequest
    ): DnsRecordDto {
        return dnsService.createRecord(record).asDnsRecordDto()
    }

    @Operation(
        summary = "Update a DNS record",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Record updated"
        ),
        ApiResponse(
            responseCode = "400",
            description = "Invalid parameter of request",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "404",
            description = "Record not-found",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "417",
            description = "Error during dns update operation against bind",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        )
    )
    @PutMapping("/{id}")
    fun updateRecord(
        @PathVariable("id") id: UUID,
        @Valid
        @RequestBody record: DnsRecordRequest
    ): DnsRecordDto {
        return dnsService.updateRecord(id, record).asDnsRecordDto()
    }

    @Operation(
        summary = "Delete a DNS record",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Record deleted"
        ),
        ApiResponse(
            responseCode = "400",
            description = "Invalid parameter of request",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "404",
            description = "Record not-found",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "417",
            description = "Error during dns update operation against bind",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        )
    )
    @DeleteMapping("/{id}")
    fun deleteRecord(
        @PathVariable("id") id: UUID,
    ) {
        dnsService.deleteRecord(id)
    }

    @Operation(
        summary = "Get a DNS record",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Record returned"
        ),
        ApiResponse(
            responseCode = "400",
            description = "Invalid parameter of request",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "404",
            description = "Record not-found",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        ),
        ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ErrorMessageDto::class)
            )]
        )
    )
    @GetMapping("/{id}")
    fun getRecord(
        @PathVariable("id") id: UUID,
    ): DnsRecordDto {
        return dnsService.getRecord(id)
    }
}