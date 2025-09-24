package de.fivesec.cloud.core.dns.utils

import java.time.Instant

class BaseEntityProvider {

    companion object {
        fun createdAt(): Instant {
            return InstantUtil.now()
        }

        fun lastUpdatedAt(): Instant {
            return InstantUtil.now()
        }

        fun createdBy(): String {
            return getUserName()
        }

        fun lastUpdatedBy(): String {
            return getUserName()
        }

        private fun getUserName(): String {
            // TODO: Implement this
            return "system"
            // return UserHelper.getAuthorizedUser()?.username ?: ""
        }
    }
}
