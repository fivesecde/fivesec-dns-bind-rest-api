package de.fivesec.cloud.core.dns.exceptions

class NotFoundException(message: String) : RuntimeException(message)

class ValidationErrorException(message: String) : RuntimeException(message)

class AlreadyExistsException(message: String) : RuntimeException(message)

class BindException(message: String) : RuntimeException(message)