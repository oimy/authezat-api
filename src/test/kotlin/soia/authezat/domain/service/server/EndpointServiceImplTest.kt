package soia.authezat.domain.service.server

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.domain.service.server.values.Endpoint
import soia.authezat.infra.database.dolphin.access.RoleEndpointRelationRepository
import soia.authezat.infra.database.dolphin.access.RoleRepository
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.account.UserRepositoryMock
import soia.authezat.infra.database.dolphin.server.*
import soia.authezat.infra.database.dolphin.server.enums.EndpointMethod
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.Default::class)
class EndpointServiceImplTest(
    @param:Mock private val serverRepository: ServerRepository,
    @param:Mock private val endpointRepository: EndpointRepository,
    @param:Mock private val endpointDetailRepository: EndpointDetailRepository,
    @param:Mock private val userRepository: UserRepository,
    @param:Mock private val roleRepository: RoleRepository,
    @param:Mock private val roleEndpointRelationRepository: RoleEndpointRelationRepository,
) {
    private val endpointService: EndpointService = EndpointServiceImpl(
        endpointRepository = endpointRepository,
        endpointDetailRepository = endpointDetailRepository,
        serverRepository = serverRepository,
        userRepository = userRepository,
        roleRepository = roleRepository,
        roleEndpointRelationRepository = roleEndpointRelationRepository
    )

    @Nested
    inner class FindAllByServerSrlTest {
        @Test
        @DisplayName("유효한 서버 srl이 주어졌을 때, 해당 서버 srl와 일치하는 Endpoint들을 반환합니다.")
        fun test_10() {
            // given
            val givenServerSrl: Long = serverEntities[0].srl
            setServerAccessible(true)
            endpointRepositoryMock.findAllByServerFetchRole()

            // when
            val actualEndpoints: List<Endpoint> = endpointService.findAllByServerSrlFetchRole(givenServerSrl, accessedBy = userEntities[0].uuid)

            // then
            val expectEndpointSize = 2
            assertEquals(expectEndpointSize, actualEndpoints.size)
        }

        @Test
        @DisplayName("유효하지 않은 서버 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            val givenServerSrl: Long = serverEntities[0].srl * -1

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.findAllByServerSrlFetchRole(givenServerSrl, accessedBy = userEntities[0].uuid)
            }
        }

        @Test
        @DisplayName("서버에 접근할 수 없는 사용자가 주어졌을 때, IllegalArgumentException을 일으킵니다.")
        fun test_30() {
            // given
            val givenServerSrl: Long = serverEntities[0].srl
            setServerAccessible(false)

            // when & then
            assertThrows<IllegalArgumentException> {
                endpointService.findAllByServerSrlFetchRole(givenServerSrl, accessedBy = userEntities[0].uuid)
            }
        }
    }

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
    private val endpointEntities = listOf(
        EndpointEntity(server = serverEntities[0], method = EndpointMethod.GET, path = "/sample-1").commit(srl = 1L),
        EndpointEntity(server = serverEntities[0], method = EndpointMethod.POST, path = "/sample-2").commit(srl = 2L)
    )
    private val endpointRepositoryMock = EndpointRepositoryMock(endpointRepository, endpointEntities)

    @BeforeEach
    fun setMocks() {
        userRepositoryMock.findByUuid()
        serverRepositoryMock.findById()
    }

    private fun setServerAccessible(accessible: Boolean) {
        whenever { roleRepository.existsByUserAndServer(any(), any()) } answer { accessible }
    }

}