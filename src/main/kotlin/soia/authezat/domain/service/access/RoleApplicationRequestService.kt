package soia.authezat.domain.service.access

import soia.authezat.domain.service.access.values.FetchedRoleUserRequest
import soia.authezat.domain.service.access.values.RoleUserRequest
import soia.authezat.infra.database.dolphin.access.enums.RoleUserAccessType
import soia.authezat.infra.database.dolphin.base.enums.RequestStatus
import java.util.UUID

interface RoleApplicationRequestService {

    fun save(roleSrl: Long, accessType: RoleUserAccessType, content: String, createdBy: UUID)

    fun findAllByStatusInAndCreatedBy(statuses: Collection<RequestStatus>, createdBy: UUID): List<RoleUserRequest>

    fun findAllByStatusFetchUser(status: RequestStatus, accessedBy: UUID): List<FetchedRoleUserRequest>

    fun accept(srl: Long, acceptedBy: UUID)

    fun reject(srl: Long, reason: String, rejectedBy: UUID)

    fun delete(srl: Long, deletedBy: UUID)

}