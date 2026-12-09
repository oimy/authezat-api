package soia.authezat.infra.database.auditor

import java.util.UUID

object AuditorContextHolder {

    private val currentAuditor = ThreadLocal<UUID?>()

    fun setAuditor(auditor: UUID?) {
        currentAuditor.set(auditor)
    }

    fun getAuditor(): UUID? = currentAuditor.get()

    fun clear() {
        currentAuditor.remove()
    }

}