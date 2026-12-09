package soia.authezat.domain.service.server

import soia.authezat.app.controller.server.payloads.EndpointDetailSavePayload
import soia.authezat.app.controller.server.payloads.EndpointSavePayload
import soia.authezat.domain.service.server.values.Endpoint
import soia.authezat.domain.service.server.values.EndpointDetail
import java.time.LocalDateTime
import java.util.UUID

interface EndpointService {

    fun saveAll(serverSrl: Long, endpointSaves: List<EndpointSavePayload>, createdBy: UUID)

    fun findAllByServerSrlFetchRole(serverSrl: Long, accessedBy: UUID): List<Endpoint>

    fun findAllByModifiedAtGreaterThenFetchRole(afterModifiedAt: LocalDateTime): List<Endpoint>

    fun findBySrlFetchRole(srl: Long): Endpoint

    fun getDetailOrNull(srl: Long): EndpointDetail?

    fun saveOrModifyDetail(srl: Long, detail: EndpointDetailSavePayload): EndpointDetail

    fun addRole(srl: Long, roleSrl: Long, addedBy: UUID)

    fun removeRole(srl: Long, roleSrl: Long, removedBy: UUID)

}