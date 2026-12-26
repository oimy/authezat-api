package soia.authezat.domain.service.access

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.access.values.Role
import soia.authezat.infra.database.dolphin.access.RoleEntity
import soia.authezat.infra.database.dolphin.access.RoleRepository
import soia.authezat.infra.database.dolphin.access.RoleUserRelationEntity
import soia.authezat.infra.database.dolphin.access.RoleUserRelationRepository
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.account.UserRepositoryMock
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertSame

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.Default::class)
class RoleServiceImplTest(
    @param:Mock private val roleRepository: RoleRepository,
    @param:Mock private val userRepository: UserRepository,
    @param:Mock private val roleUserRelationRepository: RoleUserRelationRepository,
) {
    private val roleService: RoleService = RoleServiceImpl(
        roleRepository = roleRepository,
        userRepository = userRepository,
        roleUserRelationRepository = roleUserRelationRepository
    )

    @Nested
    inner class SaveTest {
        @Test
        @DisplayName("유효한 사용자 uuid가 주어졌을 때, 대문자 이름의 역할을 저장하고 사용자에 연결합니다.")
        fun test_10() {
            // given
            val givenUser: UserEntity = userEntities[0]
            val savedRoles = mutableListOf<RoleEntity>()
            val savedRelations = mutableListOf<RoleUserRelationEntity>()
            userRepositoryMock.findByUuid()
            whenever { roleRepository.save(any<RoleEntity>()) } answer { invocation ->
                captureFirst<RoleEntity>().answer(invocation).also { savedRoles.add(it) }
            }
            whenever { roleUserRelationRepository.save(any<RoleUserRelationEntity>()) } answer { invocation ->
                captureFirst<RoleUserRelationEntity>().answer(invocation).also { savedRelations.add(it) }
            }

            // when
            roleService.save(name = "role-new", createdBy = givenUser.uuid)

            // then
            val actualRole: RoleEntity = savedRoles.single()
            assertEquals("ROLE-NEW", actualRole.name)

            val actualRelation: RoleUserRelationEntity = savedRelations.single()
            assertSame(actualRole, actualRelation.role)
            assertSame(givenUser, actualRelation.user)
        }

        @Test
        @DisplayName("존재하지 않는 사용자 uuid가 주어졌을 때, 저장하지 않고 EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            val givenUserUuid: UUID = UUID.randomUUID()
            userRepositoryMock.findByUuid()

            // when & then
            assertThrows<EntityNotFoundException> {
                roleService.save(name = "role-new", createdBy = givenUserUuid)
            }
            verifyNoInteractions(roleRepository, roleUserRelationRepository)
        }
    }

    @Nested
    inner class FindAllTest {
        @Test
        @DisplayName("-, 전체 역할들을 반환합니다.")
        fun test_10() {
            // given
            whenever { roleRepository.findAll() } answer { roleEntities }

            // when
            val actualRoles: List<Role> = roleService.findAll()

            // then
            assertEquals(roleEntities.map { Role(role = it) }, actualRoles)
        }

        @Test
        @DisplayName("사용자 uuid가 주어졌을 때, 해당 사용자의 역할들만 반환합니다.")
        fun test_20() {
            // given
            val givenUserUuid: UUID = userEntities[0].uuid
            whenever { roleRepository.findAllByUserUuid(givenUserUuid) } answer { listOf(roleEntities[0]) }

            // when
            val actualRoles: List<Role> = roleService.findAll(accessedBy = givenUserUuid)

            // then
            assertEquals(listOf(Role(role = roleEntities[0])), actualRoles)
        }
    }

    @Nested
    inner class FindAllByUserSrlTest {
        @Test
        @DisplayName("사용자 srl이 주어졌을 때, 해당 사용자의 역할들만 반환합니다.")
        fun test_10() {
            // given
            val givenUserSrl: Long = userEntities[0].srl
            whenever { roleRepository.findAllByUserSrl(givenUserSrl) } answer { listOf(roleEntities[0]) }

            // when
            val actualRoles: List<Role> = roleService.findAllByUserSrl(givenUserSrl)

            // then
            assertEquals(listOf(Role(role = roleEntities[0])), actualRoles)
        }
    }

    @Nested
    inner class FindAllByApplicationSrlTest {
        @Test
        @DisplayName("애플리케이션 srl이 주어졌을 때, 해당 애플리케이션의 역할들만 반환합니다.")
        fun test_10() {
            // given
            val givenApplicationSrl = 1L
            whenever { roleRepository.findAllByApplicationSrl(givenApplicationSrl) } answer { listOf(roleEntities[1]) }

            // when
            val actualRoles: List<Role> = roleService.findAllByApplicationSrl(givenApplicationSrl)

            // then
            assertEquals(listOf(Role(role = roleEntities[1])), actualRoles)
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
    private val roleEntities = listOf(
        RoleEntity(name = "ROLE-0").commit(srl = 1L),
        RoleEntity(name = "ROLE-1").commit(srl = 2L)
    )

}
