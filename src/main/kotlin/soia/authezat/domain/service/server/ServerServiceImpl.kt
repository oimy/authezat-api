package soia.authezat.domain.service.server

import jakarta.persistence.EntityNotFoundException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import soia.authezat.domain.service.server.values.Server
import soia.authezat.infra.database.dolphin.access.*
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.server.ServerEntity
import soia.authezat.infra.database.dolphin.server.ServerRepository
import java.util.*

@Service(value = "serverService")
class ServerServiceImpl(
    private val serverRepository: ServerRepository,
    private val userRepository: UserRepository,
    private val roleRepository: RoleRepository,
    private val roleServerRelationRepository: RoleServerRelationRepository,
    private val roleUserRelationRepository: RoleUserRelationRepository,
    private val securityService: SecurityService
) :
    ServerService {

    @Transactional
    override fun save(name: String, url: String, version: Short, createdBy: UUID) {
        securityService.evaluateUrlOrThrow(url = url)

        val user: UserEntity = userRepository.findByUuid(createdBy)
            ?: throw EntityNotFoundException("user not found")
        val serverRoleName = name.uppercase() + "_SERVER"
        val roleEntity = RoleEntity(name = serverRoleName)
        val savedRoleEntity: RoleEntity = roleRepository.save(roleEntity)

        val serverEntity = ServerEntity(name = name, url = url, version = version)
        val savedServerEntity: ServerEntity = serverRepository.save(serverEntity)

        val roleServerRelationEntity = RoleServerRelationEntity(server = savedServerEntity, role = savedRoleEntity)
        roleServerRelationRepository.save(roleServerRelationEntity)

        val roleUserRelationEntity = RoleUserRelationEntity(user = user, role = savedRoleEntity)
        roleUserRelationRepository.save(roleUserRelationEntity)
    }

    @Transactional
    override fun modify(srl: Long, url: String, version: Short, modifiedBy: UUID) {
        securityService.evaluateUrlOrThrow(url = url)

        val serverEntity: ServerEntity = serverRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException("server not found")
        require(roleServerRelationRepository.existsByServerAndUserUuid(server = serverEntity, uuid = modifiedBy))

        serverEntity.url = url
        serverEntity.version = version
    }

    @Transactional(readOnly = true)
    override fun findAll(): List<Server> =
        serverRepository.findAll().map { Server(server = it) }

    @Transactional(readOnly = true)
    override fun findAll(accessedBy: UUID): List<Server> {
        val user: UserEntity = userRepository.findByUuid(accessedBy)
            ?: throw EntityNotFoundException()
        return serverRepository.findAllByUserSrl(user.srl).map { Server(server = it) }
    }

}