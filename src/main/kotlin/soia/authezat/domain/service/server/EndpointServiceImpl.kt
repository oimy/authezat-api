package soia.authezat.domain.service.server

import jakarta.persistence.EntityNotFoundException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import soia.authezat.app.controller.server.payloads.EndpointDetailSavePayload
import soia.authezat.app.controller.server.payloads.EndpointSavePayload
import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.server.values.Endpoint
import soia.authezat.domain.service.server.values.EndpointDetail
import soia.authezat.infra.database.dolphin.access.RoleEndpointRelationEntity
import soia.authezat.infra.database.dolphin.access.RoleEndpointRelationRepository
import soia.authezat.infra.database.dolphin.access.RoleEntity
import soia.authezat.infra.database.dolphin.access.RoleRepository
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.server.*
import java.time.LocalDateTime
import java.util.*

@Service(value = "serverEndpointService")
class EndpointServiceImpl(
    private val endpointRepository: EndpointRepository,
    private val endpointDetailRepository: EndpointDetailRepository,
    private val serverRepository: ServerRepository,
    private val userRepository: UserRepository,
    private val roleRepository: RoleRepository,
    private val roleEndpointRelationRepository: RoleEndpointRelationRepository,
) :
    EndpointService {

    @Transactional
    override fun saveAll(serverSrl: Long, endpointSaves: List<EndpointSavePayload>, createdBy: UUID) {
        val userEntity: UserEntity = userRepository.findByUuid(createdBy)
            ?: throw EntityNotFoundException()
        val serverEntity: ServerEntity = serverRepository.findByIdOrNull(serverSrl)
            ?: throw EntityNotFoundException()
        require(roleRepository.existsByUserAndServer(user = userEntity, server = serverEntity))

        val endpointEntityPairs: List<Pair<EndpointEntity, EndpointDetailEntity>> = endpointSaves.map {
            val endpoint = EndpointEntity(server = serverEntity, method = it.method, path = it.path)
            val detail = EndpointDetailEntity(
                endpoint = endpoint,
                operationId = it.detail.operationId,
                summary = it.detail.summary,
                description = it.detail.description,
                tags = it.detail.tags,
                variables = it.detail.variables,
                parameters = it.detail.parameters,
                requestBodies = it.detail.requestBodies,
                responseBodies = it.detail.responseBodies,
            )
            Pair(endpoint, detail)
        }
        endpointRepository.saveAll(endpointEntityPairs.map { it.first })
        endpointDetailRepository.saveAll(endpointEntityPairs.map { it.second })
    }

    @Transactional(readOnly = true)
    override fun findAllByServerSrlFetchRole(serverSrl: Long, accessedBy: UUID): List<Endpoint> {
        val userEntity: UserEntity = userRepository.findByUuid(accessedBy)
            ?: throw EntityNotFoundException()
        val serverEntity: ServerEntity = serverRepository.findByIdOrNull(serverSrl)
            ?: throw EntityNotFoundException()
        require(roleRepository.existsByUserAndServer(user = userEntity, server = serverEntity))

        return endpointRepository.findAllByServerFetchRole(serverEntity)
            .map { Endpoint(endpoint = it, roles = it.roleRelations.map { Role(role = it.role) }) }
    }

    @Transactional(readOnly = true)
    override fun findAllByModifiedAtGreaterThenFetchRole(afterModifiedAt: LocalDateTime): List<Endpoint> =
        endpointRepository.findAllByModifiedAtGreaterThenFetchRole(afterModifiedAt)
            .map { endpoint ->
                val roles: List<Role> = endpoint.roleRelations.map { Role(role = it.role) }
                Endpoint(endpoint = endpoint, roles = roles)
            }

    @Transactional(readOnly = true)
    override fun findBySrlFetchRole(srl: Long): Endpoint =
        endpointRepository.findByIdOrNullFetchRole(srl)
            ?.let { endpoint ->
                val roles: List<Role> = endpoint.roleRelations.map { Role(role = it.role) }
                Endpoint(endpoint = endpoint, roles = roles)
            }
            ?: throw EntityNotFoundException()

    @Transactional(readOnly = true)
    override fun getDetailOrNull(srl: Long): EndpointDetail? {
        val endpoint: EndpointEntity = endpointRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException()

        return endpointDetailRepository.findByEndpoint(endpoint)
            ?.let { EndpointDetail(it) }
    }

    @Transactional
    override fun saveOrModifyDetail(srl: Long, detail: EndpointDetailSavePayload): EndpointDetail {
        val endpoint: EndpointEntity = endpointRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException()
        val detailEntity: EndpointDetailEntity? = endpointDetailRepository.findByEndpoint(endpoint)

        if (detailEntity == null) {
            val detailEntity = EndpointDetailEntity(
                endpoint = endpoint,
                operationId = detail.operationId,
                summary = detail.summary,
                description = detail.description,
                tags = detail.tags,
                variables = detail.variables,
                parameters = detail.parameters,
                requestBodies = detail.requestBodies,
                responseBodies = detail.responseBodies,
            )
            return EndpointDetail(endpointDetailRepository.save(detailEntity))
        }

        detailEntity.operationId = detail.operationId
        detailEntity.summary = detail.summary
        detailEntity.description = detail.description
        detailEntity.tags = detail.tags
        detailEntity.variables = detail.variables
        detailEntity.parameters = detail.parameters
        detailEntity.requestBodies = detail.requestBodies
        detailEntity.responseBodies = detail.responseBodies
        return EndpointDetail(detailEntity)
    }

    /**
     * Adds the specified role to the endpoint identified by the given serial number.
     *
     * The user identified by [addedBy] must be associated with the role being added and must have
     * access to the server that owns the endpoint. The endpoint and role must both exist.
     *
     * @param srl the serial number of the endpoint to which the role will be added
     * @param roleSrl the serial number of the role to add to the endpoint
     * @param addedBy the UUID of the user requesting the role addition
     * @throws IllegalArgumentException if the requesting user is not associated with the role or the endpoint server
     * @throws EntityNotFoundException if the endpoint or role cannot be found
     */
    @Transactional
    override fun addRole(srl: Long, roleSrl: Long, addedBy: UUID) {
        require(roleRepository.existsBySrlAndUserUuid(srl = roleSrl, uuid = addedBy))

        val endpointEntity: EndpointEntity = endpointRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException()
        require(roleRepository.existsByServerAndUserUuid(server = endpointEntity.server, uuid = addedBy))

        val roleEntity: RoleEntity = roleRepository.findByIdOrNull(roleSrl)
            ?: throw EntityNotFoundException()
        val relationEntity = RoleEndpointRelationEntity(role = roleEntity, endpoint = endpointEntity)

        endpointEntity.modify()
        roleEndpointRelationRepository.save(relationEntity)
    }

    /**
     * Removes the association between the specified endpoint and role.
     *
     * The removal is allowed only when the user identified by [removedBy] is associated with the role
     * being removed and has access to the server that owns the endpoint. If the role-endpoint relation
     * or endpoint cannot be found, the operation fails.
     *
     * @param srl the serial identifier of the endpoint from which the role is removed
     * @param roleSrl the serial identifier of the role to remove from the endpoint
     * @param removedBy the unique identifier of the user requesting the removal
     * @throws IllegalArgumentException if the requesting user is not authorized to remove the role
     * @throws EntityNotFoundException if the role-endpoint relation or endpoint cannot be found
     */
    @Transactional
    override fun removeRole(srl: Long, roleSrl: Long, removedBy: UUID) {
        require(roleRepository.existsBySrlAndUserUuid(srl = roleSrl, uuid = removedBy))

        val relationEntity: RoleEndpointRelationEntity = roleEndpointRelationRepository
            .findByRoleSrlAndEndpointSrl(roleSrl = roleSrl, endpointSrl = srl)
            ?: throw EntityNotFoundException()
        require(roleRepository.existsByServerAndUserUuid(server = relationEntity.endpoint.server, uuid = removedBy))

        roleEndpointRelationRepository.delete(relationEntity)

        val endpointEntity: EndpointEntity = endpointRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException()
        endpointEntity.modify()
    }

}