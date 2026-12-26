package soia.authezat.domain.service.access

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
import soia.authezat.captureFirst
import soia.authezat.domain.service.access.values.FetchedRoleUserRequest
import soia.authezat.domain.service.access.values.RoleUserRequest
import soia.authezat.infra.database.dolphin.access.*
import soia.authezat.infra.database.dolphin.access.enums.RoleUserAccessType
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.account.UserRepositoryMock
import soia.authezat.infra.database.dolphin.base.enums.RequestStatus
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.Default::class)
class RoleUserRequestServiceImplTest(
    @param:Mock private val roleUserRequestRepository: RoleUserRequestRepository,
    @param:Mock private val roleRepository: RoleRepository,
    @param:Mock private val userRepository: UserRepository,
    @param:Mock private val roleUserRelationRepository: RoleUserRelationRepository,
) {
    private val roleUserRequestService: RoleUserRequestService = RoleUserRequestServiceImpl(
        roleUserRequestRepository = roleUserRequestRepository,
        roleRepository = roleRepository,
        userRepository = userRepository,
        roleUserRelationRepository = roleUserRelationRepository
    )

    @Nested
    inner class SaveTest {
        @Test
        @DisplayName("유효한 역할과 사용자가 주어졌을 때, 대기 상태의 요청을 저장합니다.")
        fun test_10() {
            // given
            val savedRequests = mutableListOf<RoleUserRequestEntity>()
            setRole()
            userRepositoryMock.findByUuid()
            whenever { roleUserRequestRepository.save(any<RoleUserRequestEntity>()) } answer { invocation ->
                captureFirst<RoleUserRequestEntity>().answer(invocation).also { savedRequests.add(it) }
            }

            // when
            roleUserRequestService.save(
                roleSrl = roleEntity.srl,
                accessType = RoleUserAccessType.SERVER,
                content = "content-1",
                createdBy = requesterEntity.uuid
            )

            // then
            val actualRequest: RoleUserRequestEntity = savedRequests.single()
            assertSame(roleEntity, actualRequest.role)
            assertSame(requesterEntity, actualRequest.user)
            assertEquals(RoleUserAccessType.SERVER, actualRequest.accessType)
            assertEquals("content-1", actualRequest.content)
            assertEquals(RequestStatus.PENDING, actualRequest.status)
        }

        @Test
        @DisplayName("유효하지 않은 역할 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                roleUserRequestService.save(
                    roleSrl = roleEntity.srl * -1,
                    accessType = RoleUserAccessType.ROLE,
                    content = "content-1",
                    createdBy = requesterEntity.uuid
                )
            }
            verifyNoInteractions(roleUserRequestRepository)
        }

        @Test
        @DisplayName("존재하지 않는 사용자 uuid가 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            val givenUserUuid: UUID = UUID.randomUUID()
            setRole()
            userRepositoryMock.findByUuid()

            // when & then
            assertThrows<EntityNotFoundException> {
                roleUserRequestService.save(
                    roleSrl = roleEntity.srl,
                    accessType = RoleUserAccessType.ROLE,
                    content = "content-1",
                    createdBy = givenUserUuid
                )
            }
            verifyNoInteractions(roleUserRequestRepository)
        }
    }

    @Nested
    inner class FindAllByStatusInAndCreatedByTest {
        @Test
        @DisplayName("상태들과 생성자가 주어졌을 때, 조건에 맞는 요청들을 반환합니다.")
        fun test_10() {
            // given
            val givenStatuses = listOf(RequestStatus.PENDING, RequestStatus.REJECT)
            whenever {
                roleUserRequestRepository.findAllByStatusInAndCreatedBy(givenStatuses, requesterEntity.uuid)
            } answer { listOf(requestEntity) }

            // when
            val actualRequests: List<RoleUserRequest> = roleUserRequestService.findAllByStatusInAndCreatedBy(
                statuses = givenStatuses,
                createdBy = requesterEntity.uuid
            )

            // then
            assertEquals(listOf(RoleUserRequest(requestEntity)), actualRequests)
        }
    }

    @Nested
    inner class FindAllByStatusFetchUserTest {
        @Test
        @DisplayName("역할을 가진 사용자가 주어졌을 때, 해당 역할들에 대한 요청들을 사용자와 함께 반환합니다.")
        fun test_10() {
            // given
            whenever { roleRepository.findAllByUserUuid(approverEntity.uuid) } answer { listOf(roleEntity) }
            whenever {
                roleUserRequestRepository.findAllByStatusAndRoleInFetchUser(RequestStatus.PENDING, listOf(roleEntity))
            } answer { listOf(requestEntity) }

            // when
            val actualRequests: List<FetchedRoleUserRequest> = roleUserRequestService.findAllByStatusFetchUser(
                status = RequestStatus.PENDING,
                accessedBy = approverEntity.uuid
            )

            // then
            assertEquals(listOf(FetchedRoleUserRequest(requestEntity)), actualRequests)
        }

        @Test
        @DisplayName("역할이 없는 사용자가 주어졌을 때, 요청을 조회하지 않고 빈 목록을 반환합니다.")
        fun test_20() {
            // given
            whenever { roleRepository.findAllByUserUuid(requesterEntity.uuid) } answer { emptyList() }

            // when
            val actualRequests: List<FetchedRoleUserRequest> = roleUserRequestService.findAllByStatusFetchUser(
                status = RequestStatus.PENDING,
                accessedBy = requesterEntity.uuid
            )

            // then
            assertEquals(emptyList(), actualRequests)
            verifyNoInteractions(roleUserRequestRepository)
        }
    }

    @Nested
    inner class AcceptTest {
        @Test
        @DisplayName("역할을 가진 사용자가 승인했을 때, 요청자에게 역할을 연결하고 요청을 승인 상태로 변경합니다.")
        fun test_10() {
            // given
            val savedRelations = mutableListOf<RoleUserRelationEntity>()
            setRequest()
            setRoleAccessible()
            whenever { roleUserRelationRepository.save(any<RoleUserRelationEntity>()) } answer { invocation ->
                captureFirst<RoleUserRelationEntity>().answer(invocation).also { savedRelations.add(it) }
            }

            // when
            roleUserRequestService.accept(requestEntity.srl, acceptedBy = approverEntity.uuid)

            // then
            val actualRelation: RoleUserRelationEntity = savedRelations.single()
            assertSame(roleEntity, actualRelation.role)
            assertSame(requesterEntity, actualRelation.user)
            assertEquals(RequestStatus.APPROVE, requestEntity.status)
        }

        @Test
        @DisplayName("유효하지 않은 요청 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                roleUserRequestService.accept(requestEntity.srl * -1, acceptedBy = approverEntity.uuid)
            }
        }

        @Test
        @DisplayName("역할을 가지지 않은 사용자가 승인했을 때, 요청을 변경하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_30() {
            // given
            setRequest()

            // when & then
            assertThrows<IllegalArgumentException> {
                roleUserRequestService.accept(requestEntity.srl, acceptedBy = requesterEntity.uuid)
            }
            assertEquals(RequestStatus.PENDING, requestEntity.status)
            verifyNoInteractions(roleUserRelationRepository)
        }

        @Test
        @DisplayName("이미 거절된 요청이 주어졌을 때, IllegalArgumentException을 일으킵니다.")
        fun test_40() {
            // given
            requestEntity.reject("reason-0")
            setRequest()
            setRoleAccessible()

            // when & then
            assertThrows<IllegalArgumentException> {
                roleUserRequestService.accept(requestEntity.srl, acceptedBy = approverEntity.uuid)
            }
            assertEquals(RequestStatus.REJECT, requestEntity.status)
        }
    }

    @Nested
    inner class RejectTest {
        @Test
        @DisplayName("역할을 가진 사용자가 거절했을 때, 요청을 거절 상태로 변경하고 사유를 기록합니다.")
        fun test_10() {
            // given
            setRequest()
            setRoleAccessible()

            // when
            roleUserRequestService.reject(requestEntity.srl, reason = "reason-1", rejectedBy = approverEntity.uuid)

            // then
            assertEquals(RequestStatus.REJECT, requestEntity.status)
            assertEquals("reason-1", requestEntity.reason)
        }

        @Test
        @DisplayName("유효하지 않은 요청 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                roleUserRequestService.reject(
                    srl = requestEntity.srl * -1,
                    reason = "reason-1",
                    rejectedBy = approverEntity.uuid
                )
            }
        }

        @Test
        @DisplayName("역할을 가지지 않은 사용자가 거절했을 때, 요청을 변경하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_30() {
            // given
            setRequest()

            // when & then
            assertThrows<IllegalArgumentException> {
                roleUserRequestService.reject(
                    srl = requestEntity.srl,
                    reason = "reason-1",
                    rejectedBy = requesterEntity.uuid
                )
            }
            assertEquals(RequestStatus.PENDING, requestEntity.status)
            assertNull(requestEntity.reason)
        }
    }

    @Nested
    inner class DeleteTest {
        @Test
        @DisplayName("역할을 가진 사용자가 승인되지 않은 요청을 삭제했을 때, 요청을 삭제합니다.")
        fun test_10() {
            // given
            setRequest()
            setRoleAccessible()

            // when
            roleUserRequestService.delete(requestEntity.srl, deletedBy = approverEntity.uuid)

            // then
            verify(roleUserRequestRepository).delete(requestEntity)
        }

        @Test
        @DisplayName("유효하지 않은 요청 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                roleUserRequestService.delete(requestEntity.srl * -1, deletedBy = approverEntity.uuid)
            }
        }

        @Test
        @DisplayName("역할을 가지지 않은 사용자가 삭제했을 때, 삭제하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_30() {
            // given
            setRequest()

            // when & then
            assertThrows<IllegalArgumentException> {
                roleUserRequestService.delete(requestEntity.srl, deletedBy = requesterEntity.uuid)
            }
            verify(roleUserRequestRepository, never()).delete(requestEntity)
        }

        @Test
        @DisplayName("이미 승인된 요청이 주어졌을 때, 삭제하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_40() {
            // given
            requestEntity.accept()
            setRequest()
            setRoleAccessible()

            // when & then
            val actualException = assertThrows<IllegalArgumentException> {
                roleUserRequestService.delete(requestEntity.srl, deletedBy = approverEntity.uuid)
            }
            assertEquals("can't delete request which is already approved", actualException.message)
            verify(roleUserRequestRepository, never()).delete(requestEntity)
        }
    }

    private val requesterEntity = UserEntity(
        sign = SignEntity(username = "user-0", password = "password-0"),
        name = "user-0",
        email = "user-0@example.com"
    ).commit(srl = 1L)
    private val approverEntity = UserEntity(
        sign = SignEntity(username = "user-1", password = "password-1"),
        name = "user-1",
        email = "user-1@example.com"
    ).commit(srl = 2L)
    private val userRepositoryMock = UserRepositoryMock(userRepository, listOf(requesterEntity, approverEntity))
    private val roleEntity = RoleEntity(name = "ROLE-0").commit(srl = 1L)
    private val requestEntity = RoleUserRequestEntity(
        role = roleEntity,
        user = requesterEntity,
        accessType = RoleUserAccessType.ROLE,
        content = "content-0"
    ).commit(srl = 1L)

    private fun setRole() {
        whenever { roleRepository.findById(roleEntity.srl) } answer { Optional.of(roleEntity) }
    }

    private fun setRequest() {
        whenever { roleUserRequestRepository.findById(requestEntity.srl) } answer { Optional.of(requestEntity) }
    }

    private fun setRoleAccessible() {
        whenever { roleRepository.existsBySrlAndUserUuid(roleEntity.srl, approverEntity.uuid) } answer { true }
    }

}
