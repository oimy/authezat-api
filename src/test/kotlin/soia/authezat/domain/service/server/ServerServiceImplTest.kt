package soia.authezat.domain.service.server

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.server.values.Server
import soia.authezat.infra.database.dolphin.access.RoleEntity
import soia.authezat.infra.database.dolphin.access.RoleRepository
import soia.authezat.infra.database.dolphin.access.RoleServerRelationEntity
import soia.authezat.infra.database.dolphin.access.RoleServerRelationRepository
import soia.authezat.infra.database.dolphin.access.RoleUserRelationEntity
import soia.authezat.infra.database.dolphin.access.RoleUserRelationRepository
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.account.UserRepositoryMock
import soia.authezat.infra.database.dolphin.server.ServerEntity
import soia.authezat.infra.database.dolphin.server.ServerRepository
import soia.authezat.infra.database.dolphin.server.ServerRepositoryMock
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertSame

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class ServerServiceImplTest(
    @param:Mock private val serverRepository: ServerRepository,
    @param:Mock private val userRepository: UserRepository,
    @param:Mock private val roleRepository: RoleRepository,
    @param:Mock private val roleServerRelationRepository: RoleServerRelationRepository,
    @param:Mock private val roleUserRelationRepository: RoleUserRelationRepository,
    @param:Mock private val securityService: SecurityService,
) {

    @Test
    @Order(10)
    @DisplayName("-, findAll을 호출하면, 전체 서버들을 반환합니다.")
    fun test_10_findAll() {
        // given
        serverRepositoryMock.findAll()

        // when
        val actualServers: List<Server> = serverService.findAll()

        // then
        val expectServerCount = serverEntities.size
        assertEquals(expectServerCount, actualServers.size)
    }

    @Test
    @Order(20)
    @DisplayName("유효한 사용자 uuid가 주어졌을 때, findAll을 호출하면, 해당 사용자가 접근할 수 있는 서버들을 반환합니다.")
    fun test_20_findAll() {
        // given
        val givenUser: UserEntity = userEntities[0]
        whenever { serverRepository.findAllByUserSrl(givenUser.srl) } answer { serverEntities }

        // when
        val actualServers: List<Server> = serverService.findAll(accessedBy = givenUser.uuid)

        // then
        val expectServers: List<Server> = serverEntities.map { Server(server = it) }
        assertEquals(expectServers, actualServers)
    }

    @Test
    @Order(30)
    @DisplayName("존재하지 않는 사용자 uuid가 주어졌을 때, findAll을 호출하면, EntityNotFoundException을 일으킵니다.")
    fun test_30_findAll() {
        // given
        val givenUserUuid: UUID = UUID.randomUUID()

        // when & then
        assertThrows<EntityNotFoundException> {
            serverService.findAll(accessedBy = givenUserUuid)
        }
    }

    @Test
    @Order(40)
    @DisplayName("유효한 사용자 uuid가 주어졌을 때, save를 호출하면, 서버와 서버 역할을 저장하고 서버와 사용자에 역할을 연결합니다.")
    fun test_40_save() {
        // given
        val givenUser: UserEntity = userEntities[0]
        val savedRoles = mutableListOf<RoleEntity>()
        val savedServers = mutableListOf<ServerEntity>()
        val savedServerRelations = mutableListOf<RoleServerRelationEntity>()
        val savedUserRelations = mutableListOf<RoleUserRelationEntity>()
        whenever { roleRepository.save(any<RoleEntity>()) } answer { invocation ->
            captureFirst<RoleEntity>().answer(invocation).also { savedRoles.add(it) }
        }
        whenever { serverRepository.save(any<ServerEntity>()) } answer { invocation ->
            captureFirst<ServerEntity>().answer(invocation).also { savedServers.add(it) }
        }
        whenever { roleServerRelationRepository.save(any<RoleServerRelationEntity>()) } answer { invocation ->
            captureFirst<RoleServerRelationEntity>().answer(invocation).also { savedServerRelations.add(it) }
        }
        whenever { roleUserRelationRepository.save(any<RoleUserRelationEntity>()) } answer { invocation ->
            captureFirst<RoleUserRelationEntity>().answer(invocation).also { savedUserRelations.add(it) }
        }

        // when
        serverService.save(name = "server-1", url = "localhost-1:1234", version = 2, createdBy = givenUser.uuid)

        // then
        val actualRole: RoleEntity = savedRoles.single()
        assertEquals("SERVER-1_SERVER", actualRole.name)

        val actualServer: ServerEntity = savedServers.single()
        assertEquals("server-1", actualServer.name)
        assertEquals("localhost-1:1234", actualServer.url)
        assertEquals(2, actualServer.version)

        val actualServerRelation: RoleServerRelationEntity = savedServerRelations.single()
        assertSame(actualServer, actualServerRelation.server)
        assertSame(actualRole, actualServerRelation.role)

        val actualUserRelation: RoleUserRelationEntity = savedUserRelations.single()
        assertSame(givenUser, actualUserRelation.user)
        assertSame(actualRole, actualUserRelation.role)
    }

    @Test
    @Order(50)
    @DisplayName("존재하지 않는 사용자 uuid가 주어졌을 때, save를 호출하면, 아무것도 저장하지 않고 EntityNotFoundException을 일으킵니다.")
    fun test_50_save() {
        // given
        val givenUserUuid: UUID = UUID.randomUUID()

        // when & then
        assertThrows<EntityNotFoundException> {
            serverService.save(name = "server-1", url = "localhost-1:1234", version = 1, createdBy = givenUserUuid)
        }
        verifyNoInteractions(
            serverRepository, roleRepository, roleServerRelationRepository, roleUserRelationRepository
        )
    }

    private val serverService = ServerServiceImpl(
        serverRepository = serverRepository,
        userRepository = userRepository,
        roleRepository = roleRepository,
        roleServerRelationRepository = roleServerRelationRepository,
        roleUserRelationRepository = roleUserRelationRepository,
        securityService = securityService
    )

    private val userEntities = listOf(
        UserEntity(
            sign = SignEntity(username = "user-0", password = "password-0"),
            name = "user-0",
            email = "user-0@example.com"
        ).commit(srl = 1L)
    )
    private val userRepositoryMock = UserRepositoryMock(userRepository, userEntities)
    private val serverEntities = listOf(
        ServerEntity(name = "server-0", url = "localhost-0:1234", version = 1).commit(srl = 1L)
    )
    private val serverRepositoryMock = ServerRepositoryMock(serverRepository, serverEntities)

    @BeforeEach
    fun setMocks() {
        userRepositoryMock.findByUuid()
    }

}