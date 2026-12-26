package soia.authezat.domain.service.server

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.anyCollection
import soia.authezat.app.controller.server.payloads.EndpointDetailSavePayload
import soia.authezat.app.controller.server.payloads.EndpointSavePayload
import soia.authezat.captureFirst
import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.server.values.Endpoint
import soia.authezat.domain.service.server.values.EndpointDetail
import soia.authezat.infra.database.dolphin.access.RoleEndpointRelationEntity
import soia.authezat.infra.database.dolphin.access.RoleEndpointRelationRepository
import soia.authezat.infra.database.dolphin.access.RoleEntity
import soia.authezat.infra.database.dolphin.access.RoleRepository
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.account.UserRepositoryMock
import soia.authezat.infra.database.dolphin.server.*
import soia.authezat.infra.database.dolphin.server.enums.EndpointMethod
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import java.time.LocalDateTime
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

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

        @Test
        @DisplayName("존재하지 않는 사용자가 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_40() {
            // given
            val givenUserUuid: UUID = UUID.randomUUID()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.findAllByServerSrlFetchRole(serverEntities[0].srl, accessedBy = givenUserUuid)
            }
        }

        @Test
        @DisplayName("역할이 연결된 Endpoint가 있을 때, 역할을 포함하여 반환합니다.")
        fun test_50() {
            // given
            setServerAccessible(true)
            endpointRepositoryMock.findAllByServerFetchRole()

            // when
            val actualEndpoints: List<Endpoint> =
                endpointService.findAllByServerSrlFetchRole(serverEntities[0].srl, accessedBy = userEntities[0].uuid)

            // then
            val expectRoles: List<List<Role>> = listOf(listOf(Role(role = roleEntities[0])), emptyList())
            assertEquals(expectRoles, actualEndpoints.map { it.roles })
        }
    }

    @Nested
    inner class SaveAllTest {
        @Test
        @DisplayName("접근할 수 있는 서버가 주어졌을 때, Endpoint와 상세 정보를 함께 저장합니다.")
        fun test_10() {
            // given
            setServerAccessible(true)
            val savedEndpoints = mutableListOf<EndpointEntity>()
            val savedDetails = mutableListOf<EndpointDetailEntity>()
            whenever { endpointRepository.saveAll(anyCollection<EndpointEntity>()) } answer { invocation ->
                captureFirst<List<EndpointEntity>>().answer(invocation).also { savedEndpoints.addAll(it) }
            }
            whenever { endpointDetailRepository.saveAll(anyCollection<EndpointDetailEntity>()) } answer { invocation ->
                captureFirst<List<EndpointDetailEntity>>().answer(invocation).also { savedDetails.addAll(it) }
            }

            // when
            endpointService.saveAll(
                serverSrl = serverEntities[0].srl,
                endpointSaves = listOf(givenEndpointSave),
                createdBy = userEntities[0].uuid
            )

            // then
            val actualEndpoint: EndpointEntity = savedEndpoints.single()
            assertSame(serverEntities[0], actualEndpoint.server)
            assertEquals(givenEndpointSave.method, actualEndpoint.method)
            assertEquals(givenEndpointSave.path, actualEndpoint.path)

            val actualDetail: EndpointDetailEntity = savedDetails.single()
            assertSame(actualEndpoint, actualDetail.endpoint)
            assertDetailEquals(givenDetailSave, actualDetail)
        }

        @Test
        @DisplayName("존재하지 않는 사용자가 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            val givenUserUuid: UUID = UUID.randomUUID()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.saveAll(serverEntities[0].srl, listOf(givenEndpointSave), createdBy = givenUserUuid)
            }
        }

        @Test
        @DisplayName("유효하지 않은 서버 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            val givenServerSrl: Long = serverEntities[0].srl * -1

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.saveAll(givenServerSrl, listOf(givenEndpointSave), createdBy = userEntities[0].uuid)
            }
        }

        @Test
        @DisplayName("서버에 접근할 수 없는 사용자가 주어졌을 때, 저장하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_40() {
            // given
            setServerAccessible(false)

            // when & then
            assertThrows<IllegalArgumentException> {
                endpointService.saveAll(
                    serverSrl = serverEntities[0].srl,
                    endpointSaves = listOf(givenEndpointSave),
                    createdBy = userEntities[0].uuid
                )
            }
            verifyNoInteractions(endpointDetailRepository)
        }
    }

    @Nested
    inner class FindAllByModifiedAtGreaterThenFetchRoleTest {
        @Test
        @DisplayName("기준 시각이 주어졌을 때, 그 이후에 수정된 Endpoint들만 역할과 함께 반환합니다.")
        fun test_10() {
            // given
            val givenModifiedAt: LocalDateTime = LocalDateTime.now().minusDays(1)
            endpointEntities[1].modifiedAt = givenModifiedAt.minusDays(1)
            endpointRepositoryMock.findAllByModifiedAtGreaterThenFetchRole()

            // when
            val actualEndpoints: List<Endpoint> =
                endpointService.findAllByModifiedAtGreaterThenFetchRole(givenModifiedAt)

            // then
            val expectEndpoint = Endpoint(endpoint = endpointEntities[0], roles = listOf(Role(role = roleEntities[0])))
            assertEquals(listOf(expectEndpoint), actualEndpoints)
        }
    }

    @Nested
    inner class FindBySrlFetchRoleTest {
        @Test
        @DisplayName("유효한 srl이 주어졌을 때, 역할을 포함한 Endpoint를 반환합니다.")
        fun test_10() {
            // given
            endpointRepositoryMock.findByIdOrNullFetchRole()

            // when
            val actualEndpoint: Endpoint = endpointService.findBySrlFetchRole(endpointEntities[0].srl)

            // then
            val expectEndpoint = Endpoint(endpoint = endpointEntities[0], roles = listOf(Role(role = roleEntities[0])))
            assertEquals(expectEndpoint, actualEndpoint)
        }

        @Test
        @DisplayName("유효하지 않은 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            endpointRepositoryMock.findByIdOrNullFetchRole()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.findBySrlFetchRole(endpointEntities[0].srl * -1)
            }
        }
    }

    @Nested
    inner class GetDetailOrNullTest {
        @Test
        @DisplayName("상세 정보가 있는 Endpoint srl이 주어졌을 때, 상세 정보를 반환합니다.")
        fun test_10() {
            // given
            endpointRepositoryMock.findById()
            setDetail(endpointEntities[0], detailEntity)

            // when
            val actualDetail: EndpointDetail? = endpointService.getDetailOrNull(endpointEntities[0].srl)

            // then
            assertEquals(EndpointDetail(detailEntity), actualDetail)
        }

        @Test
        @DisplayName("상세 정보가 없는 Endpoint srl이 주어졌을 때, null을 반환합니다.")
        fun test_20() {
            // given
            endpointRepositoryMock.findById()

            // when
            val actualDetail: EndpointDetail? = endpointService.getDetailOrNull(endpointEntities[1].srl)

            // then
            assertNull(actualDetail)
        }

        @Test
        @DisplayName("유효하지 않은 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            endpointRepositoryMock.findById()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.getDetailOrNull(endpointEntities[0].srl * -1)
            }
        }
    }

    @Nested
    inner class SaveOrModifyDetailTest {
        @Test
        @DisplayName("상세 정보가 없는 Endpoint srl이 주어졌을 때, 상세 정보를 새로 저장합니다.")
        fun test_10() {
            // given
            val savedDetails = mutableListOf<EndpointDetailEntity>()
            endpointRepositoryMock.findById()
            whenever { endpointDetailRepository.save(any<EndpointDetailEntity>()) } answer { invocation ->
                captureFirst<EndpointDetailEntity>().answer(invocation).commit(srl = 2L).also { savedDetails.add(it) }
            }

            // when
            val actualDetail: EndpointDetail =
                endpointService.saveOrModifyDetail(endpointEntities[1].srl, givenDetailSave)

            // then
            val savedDetail: EndpointDetailEntity = savedDetails.single()
            assertSame(endpointEntities[1], savedDetail.endpoint)
            assertDetailEquals(givenDetailSave, savedDetail)
            assertEquals(EndpointDetail(savedDetail), actualDetail)
        }

        @Test
        @DisplayName("상세 정보가 있는 Endpoint srl이 주어졌을 때, 새로 저장하지 않고 기존 상세 정보를 수정합니다.")
        fun test_20() {
            // given
            endpointRepositoryMock.findById()
            setDetail(endpointEntities[0], detailEntity)

            // when
            val actualDetail: EndpointDetail =
                endpointService.saveOrModifyDetail(endpointEntities[0].srl, givenDetailSave)

            // then
            assertDetailEquals(givenDetailSave, detailEntity)
            assertEquals(EndpointDetail(detailEntity), actualDetail)
            verify(endpointDetailRepository, never()).save(detailEntity)
        }

        @Test
        @DisplayName("유효하지 않은 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            endpointRepositoryMock.findById()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.saveOrModifyDetail(endpointEntities[0].srl * -1, givenDetailSave)
            }
        }
    }

    @Nested
    inner class AddRoleTest {
        @Test
        @DisplayName("역할과 서버에 모두 접근할 수 있을 때, Endpoint에 역할을 연결하고 수정 시각을 갱신합니다.")
        fun test_10() {
            // given
            val givenEndpoint: EndpointEntity = endpointEntities[1]
            val beforeModifiedAt: LocalDateTime = LocalDateTime.now().minusDays(1)
            givenEndpoint.modifiedAt = beforeModifiedAt
            val savedRelations = mutableListOf<RoleEndpointRelationEntity>()
            setRoleAccessible()
            setEndpointServerAccessible()
            endpointRepositoryMock.findById()
            whenever { roleRepository.findById(roleEntities[0].srl) } answer { Optional.of(roleEntities[0]) }
            whenever { roleEndpointRelationRepository.save(any<RoleEndpointRelationEntity>()) } answer { invocation ->
                captureFirst<RoleEndpointRelationEntity>().answer(invocation).also { savedRelations.add(it) }
            }

            // when
            endpointService.addRole(givenEndpoint.srl, roleEntities[0].srl, addedBy = userEntities[0].uuid)

            // then
            val actualRelation: RoleEndpointRelationEntity = savedRelations.single()
            assertSame(roleEntities[0], actualRelation.role)
            assertSame(givenEndpoint, actualRelation.endpoint)
            assertTrue(givenEndpoint.modifiedAt > beforeModifiedAt)
        }

        @Test
        @DisplayName("사용자가 역할을 가지고 있지 않을 때, IllegalArgumentException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<IllegalArgumentException> {
                endpointService.addRole(endpointEntities[0].srl, roleEntities[0].srl, addedBy = userEntities[0].uuid)
            }
            verifyNoInteractions(roleEndpointRelationRepository)
        }

        @Test
        @DisplayName("유효하지 않은 Endpoint srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            setRoleAccessible()
            endpointRepositoryMock.findById()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.addRole(
                    srl = endpointEntities[0].srl * -1,
                    roleSrl = roleEntities[0].srl,
                    addedBy = userEntities[0].uuid
                )
            }
        }

        @Test
        @DisplayName("사용자가 Endpoint의 서버에 접근할 수 없을 때, IllegalArgumentException을 일으킵니다.")
        fun test_40() {
            // given
            setRoleAccessible()
            endpointRepositoryMock.findById()

            // when & then
            assertThrows<IllegalArgumentException> {
                endpointService.addRole(endpointEntities[0].srl, roleEntities[0].srl, addedBy = userEntities[0].uuid)
            }
            verifyNoInteractions(roleEndpointRelationRepository)
        }

        @Test
        @DisplayName("역할이 존재하지 않을 때, EntityNotFoundException을 일으킵니다.")
        fun test_50() {
            // given
            setRoleAccessible()
            setEndpointServerAccessible()
            endpointRepositoryMock.findById()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.addRole(endpointEntities[0].srl, roleEntities[0].srl, addedBy = userEntities[0].uuid)
            }
            verifyNoInteractions(roleEndpointRelationRepository)
        }
    }

    @Nested
    inner class RemoveRoleTest {
        @Test
        @DisplayName("역할과 서버에 모두 접근할 수 있을 때, 역할 연결을 삭제하고 Endpoint의 수정 시각을 갱신합니다.")
        fun test_10() {
            // given
            val givenEndpoint: EndpointEntity = endpointEntities[0]
            val beforeModifiedAt: LocalDateTime = LocalDateTime.now().minusDays(1)
            givenEndpoint.modifiedAt = beforeModifiedAt
            setRoleAccessible()
            setEndpointServerAccessible()
            setRelation()
            endpointRepositoryMock.findById()

            // when
            endpointService.removeRole(givenEndpoint.srl, roleEntities[0].srl, removedBy = userEntities[0].uuid)

            // then
            verify(roleEndpointRelationRepository).delete(givenEndpoint.roleRelations[0])
            assertTrue(givenEndpoint.modifiedAt > beforeModifiedAt)
        }

        @Test
        @DisplayName("사용자가 역할을 가지고 있지 않을 때, IllegalArgumentException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<IllegalArgumentException> {
                endpointService.removeRole(
                    srl = endpointEntities[0].srl,
                    roleSrl = roleEntities[0].srl,
                    removedBy = userEntities[0].uuid
                )
            }
            verifyNoInteractions(roleEndpointRelationRepository)
        }

        @Test
        @DisplayName("Endpoint에 연결되지 않은 역할이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            setRoleAccessible()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.removeRole(
                    srl = endpointEntities[1].srl,
                    roleSrl = roleEntities[0].srl,
                    removedBy = userEntities[0].uuid
                )
            }
        }

        @Test
        @DisplayName("사용자가 Endpoint의 서버에 접근할 수 없을 때, 삭제하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_40() {
            // given
            setRoleAccessible()
            setRelation()

            // when & then
            assertThrows<IllegalArgumentException> {
                endpointService.removeRole(
                    srl = endpointEntities[0].srl,
                    roleSrl = roleEntities[0].srl,
                    removedBy = userEntities[0].uuid
                )
            }
            verify(roleEndpointRelationRepository, never()).delete(endpointEntities[0].roleRelations[0])
        }

        @Test
        @DisplayName("역할 연결은 있지만 Endpoint를 찾을 수 없을 때, EntityNotFoundException을 일으킵니다.")
        fun test_50() {
            // given
            setRoleAccessible()
            setEndpointServerAccessible()
            setRelation()

            // when & then
            assertThrows<EntityNotFoundException> {
                endpointService.removeRole(
                    srl = endpointEntities[0].srl,
                    roleSrl = roleEntities[0].srl,
                    removedBy = userEntities[0].uuid
                )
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
    private val roleEntities = listOf(
        RoleEntity(name = "ROLE-0").commit(srl = 1L)
    )
    private val endpointEntities = listOf(
        EndpointEntity(server = serverEntities[0], method = EndpointMethod.GET, path = "/sample-1").commit(srl = 1L)
            .also { it.roleRelations.add(RoleEndpointRelationEntity(role = roleEntities[0], endpoint = it).commit()) },
        EndpointEntity(server = serverEntities[0], method = EndpointMethod.POST, path = "/sample-2").commit(srl = 2L)
    )
    private val endpointRepositoryMock = EndpointRepositoryMock(endpointRepository, endpointEntities)
    private val detailEntity = EndpointDetailEntity(
        endpoint = endpointEntities[0],
        operationId = "operation-0",
        summary = null,
        description = null,
        tags = emptyList(),
        variables = emptyList(),
        parameters = emptyList(),
        requestBodies = emptyList(),
        responseBodies = emptyList()
    ).commit(srl = 1L)

    private val givenDetailSave = EndpointDetailSavePayload(
        operationId = "operation-1",
        summary = "summary-1",
        description = "description-1",
        tags = listOf("tag-1"),
        variables = listOf(mapOf("name" to "variable-1")),
        parameters = listOf(mapOf("name" to "parameter-1")),
        requestBodies = listOf(mapOf("name" to "request-1")),
        responseBodies = listOf(mapOf("name" to "response-1"))
    )
    private val givenEndpointSave = EndpointSavePayload(
        method = EndpointMethod.PUT,
        path = "/sample-3",
        detail = givenDetailSave
    )

    @BeforeEach
    fun setMocks() {
        userRepositoryMock.findByUuid()
        serverRepositoryMock.findById()
    }

    private fun setServerAccessible(accessible: Boolean) {
        whenever { roleRepository.existsByUserAndServer(any(), any()) } answer { accessible }
    }

    private fun setRoleAccessible() {
        whenever { roleRepository.existsBySrlAndUserUuid(roleEntities[0].srl, userEntities[0].uuid) } answer { true }
    }

    private fun setEndpointServerAccessible() {
        whenever {
            roleRepository.existsByServerAndUserUuid(serverEntities[0], userEntities[0].uuid)
        } answer { true }
    }

    private fun setRelation() {
        whenever {
            roleEndpointRelationRepository.findByRoleSrlAndEndpointSrl(roleEntities[0].srl, endpointEntities[0].srl)
        } answer { endpointEntities[0].roleRelations[0] }
    }

    private fun setDetail(endpoint: EndpointEntity, detail: EndpointDetailEntity) {
        whenever { endpointDetailRepository.findByEndpoint(endpoint) } answer { detail }
    }

    private fun assertDetailEquals(expect: EndpointDetailSavePayload, actual: EndpointDetailEntity) {
        assertEquals(expect.operationId, actual.operationId)
        assertEquals(expect.summary, actual.summary)
        assertEquals(expect.description, actual.description)
        assertEquals(expect.tags, actual.tags)
        assertEquals(expect.variables, actual.variables)
        assertEquals(expect.parameters, actual.parameters)
        assertEquals(expect.requestBodies, actual.requestBodies)
        assertEquals(expect.responseBodies, actual.responseBodies)
    }

}