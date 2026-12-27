package soia.authezat.infra.database.dolphin.base

import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.MappedSuperclass
import soia.authezat.infra.database.dolphin.base.enums.JobStatus

@MappedSuperclass
abstract class JobEntity(
    @Enumerated(value = EnumType.STRING)
    var status: JobStatus = JobStatus.PENDING,

    var reason: String? = null,
) :
    BaseEntity() {

    fun progress() {
        require(this.status == JobStatus.PENDING)
        this.status = JobStatus.PROGRESS
    }

    fun restart() {
        require(this.status != JobStatus.PENDING)
        this.status = JobStatus.PROGRESS
    }

    fun success() {
        require(this.status == JobStatus.PROGRESS)
        this.status = JobStatus.SUCCESS
    }

    fun fail(reason: String) {
        require(this.status == JobStatus.PROGRESS)
        this.status = JobStatus.FAIL
        this.reason = reason
    }

}