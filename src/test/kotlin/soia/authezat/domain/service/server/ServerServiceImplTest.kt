package soia.authezat.domain.service.server

import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.domain.service.server.values.Server
import soia.authezat.infra.database.dolphin.access.RoleRepository
import soia.authezat.infra.database.dolphin.access.RoleServerRelationRepository
import soia.authezat.infra.database.dolphin.access.RoleUserRelationRepository
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.server.ServerEntity
import soia.authezat.infra.database.dolphin.server.ServerRepository
import soia.authezat.infra.database.dolphin.server.ServerRepositoryMock
import soia.authezat.mock.utils.commit
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class ServerServiceImplTest(
    @param:Mock private val serverRepository: ServerRepository,
    @param:Mock private val userRepository: UserRepository,
    @param:Mock private val roleRepository: RoleRepository,
    @param:Mock private val roleServerRelationRepository: RoleServerRelationRepository,
    @param:Mock private val roleUserRelationRepository: RoleUserRelationRepository,
) {

    @Test
    @Order(10)
    @DisplayName("-, findAll을 호출하면, 전체 서버들을 반환합니다.")
    fun test_10_findAll() {
        // given

        // when
        val actualServers: List<Server> = serverService.findAll()

        // then
        val expectServerCount = serverEntities.size
        assertEquals(expectServerCount, actualServers.size)
    }

    private val serverService = ServerServiceImpl(
        serverRepository = serverRepository,
        userRepository = userRepository,
        roleRepository = roleRepository,
        roleServerRelationRepository = roleServerRelationRepository,
        roleUserRelationRepository = roleUserRelationRepository
    )

    private val serverEntities = listOf(
        ServerEntity(name = "server-0", url = "localhost-0:1234", version = 1).commit(srl = 1L)
    )
    private val serverRepositoryMock = ServerRepositoryMock(serverRepository, serverEntities)

    @BeforeEach
    fun setMocks() {
        serverRepositoryMock.findAll()
    }

}