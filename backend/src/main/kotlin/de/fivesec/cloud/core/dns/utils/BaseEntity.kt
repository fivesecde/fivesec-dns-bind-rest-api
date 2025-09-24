package de.fivesec.cloud.core.dns.utils

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.MappedSuperclass
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.io.Serializable
import java.time.Instant

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class BaseEntity(
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant,
    @LastModifiedDate @Column(name = "last_updated_at") var lastUpdatedAt: Instant,
    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false) var createdBy: String,
    @LastModifiedBy @Column(name = "last_updated_by") var lastUpdatedBy: String
) : Serializable
