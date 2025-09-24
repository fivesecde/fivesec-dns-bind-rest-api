package de.fivesec.cloud.core.dns.utils

import de.fivesec.cloud.core.dns.exceptions.NotFoundException
import org.springframework.data.repository.CrudRepository
import java.util.*

fun <T> CrudRepository<T, UUID>.findIfPresentOrThrow(id: String?, clazz: Class<T>): T? {
    if (id == null) {
        return null
    }
    return findOrThrow(id, clazz)
}

fun <T> CrudRepository<T, UUID>.findOrThrow(id: String?, clazz: Class<T>): T {
    val uuid = UUID.fromString(id)
    return this.findOrThrow(uuid, clazz)
}

fun <T> CrudRepository<T, UUID>.findOrThrow(id: UUID, clazz: Class<T>): T {
    return findById(id).orElse(null)
        ?: throw NotFoundException(clazz.simpleName.lowercase())
}

inline fun <reified T : Any> CrudRepository<T, UUID>.findOrThrow(id: UUID): T {
    return findById(id).orElse(null)
        ?: throw NotFoundException(T::class.java.simpleName.lowercase())
}
