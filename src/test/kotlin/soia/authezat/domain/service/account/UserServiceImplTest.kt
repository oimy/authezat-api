package soia.authezat.domain.service.account

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.crypto.password.PasswordEncoder
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.account.values.User
import soia.authezat.infra.database.dolphin.access.RoleEntity
import soia.authezat.infra.database.dolphin.access.RoleUserRelationEntity
import soia.authezat.infra.database.dolphin.account.*
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import kotlin.test.assertEquals
import kotlin.test.assertSame

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.Default::class)
class UserServiceImplTest(
    @param:Mock private val userRepository: UserRepository,
    @param:Mock private val signRepository: SignRepository,
    @param:Mock private val passwordEncoder: PasswordEncoder,
) {
    private val userService: UserService = UserServiceImpl(
        userRepository = userRepository,
        signRepository = signRepository,
        passwordEncoder = passwordEncoder
    )

    @Nested
    inner class SaveTest {
        @Test
        @DisplayName("사용자 정보가 주어졌을 때, 암호화된 비밀번호로 사용자를 저장합니다.")
        fun test_10() {
            // given
            val savedUsers = mutableListOf<UserEntity>()
            whenever { passwordEncoder.encode("password-1") } answer { "encoded-1" }
            whenever { userRepository.save(any<UserEntity>()) } answer { invocation ->
                captureFirst<UserEntity>().answer(invocation).also { savedUsers.add(it) }
            }

            // when
            userService.save(
                name = "user-1",
                email = "user-1@example.com",
                username = "username-1",
                password = "password-1"
            )

            // then
            val actualUser: UserEntity = savedUsers.single()
            assertEquals("user-1", actualUser.name)
            assertEquals("user-1@example.com", actualUser.email)
            assertEquals("username-1", actualUser.sign.username)
            assertEquals("encoded-1", actualUser.sign.password)
            assertSame(actualUser, actualUser.sign.user)
        }

        @Test
        @DisplayName("비밀번호를 암호화하지 못했을 때, 저장하지 않고 RuntimeException을 일으킵니다.")
        fun test_20() {
            // given
            whenever { passwordEncoder.encode("password-1") } answer { null }

            // when & then
            val actualException = assertThrows<RuntimeException> {
                userService.save(
                    name = "user-1",
                    email = "user-1@example.com",
                    username = "username-1",
                    password = "password-1"
                )
            }
            assertEquals("failed to encode password", actualException.message)
            verifyNoInteractions(userRepository)
        }
    }

    @Nested
    inner class ModifyTest {
        @Test
        @DisplayName("유효한 srl이 주어졌을 때, 이름과 이메일을 수정합니다.")
        fun test_10() {
            // given
            userRepositoryMock.findById()

            // when
            userService.modify(userEntities[0].srl, name = "user-9", email = "user-9@example.com")

            // then
            assertEquals("user-9", userEntities[0].name)
            assertEquals("user-9@example.com", userEntities[0].email)
        }

        @Test
        @DisplayName("유효하지 않은 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            userRepositoryMock.findById()

            // when & then
            assertThrows<EntityNotFoundException> {
                userService.modify(userEntities[0].srl * -1, name = "user-9", email = "user-9@example.com")
            }
        }
    }

    @Nested
    inner class GetByUsernameAndPasswordTest {
        @Test
        @DisplayName("올바른 아이디와 비밀번호가 주어졌을 때, 해당 사용자를 반환합니다.")
        fun test_10() {
            // given
            setSign()
            whenever { passwordEncoder.matches("raw-0", signEntity.password) } answer { true }

            // when
            val actualUser: User = userService.getByUsernameAndPassword(signEntity.username, password = "raw-0")

            // then
            assertEquals(User(userEntities[0]), actualUser)
        }

        @Test
        @DisplayName("존재하지 않는 아이디가 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                userService.getByUsernameAndPassword(username = "unknown", password = "raw-0")
            }
        }

        @Test
        @DisplayName("비밀번호가 일치하지 않을 때, IllegalStateException을 일으킵니다.")
        fun test_30() {
            // given
            setSign()
            whenever { passwordEncoder.matches("wrong", signEntity.password) } answer { false }

            // when & then
            assertThrows<IllegalStateException> {
                userService.getByUsernameAndPassword(signEntity.username, password = "wrong")
            }
        }
    }

    @Nested
    inner class FindBySrlTest {
        @Test
        @DisplayName("유효한 srl이 주어졌을 때, 해당 사용자를 반환합니다.")
        fun test_10() {
            // given
            userRepositoryMock.findById()

            // when
            val actualUser: User = userService.findBySrl(userEntities[0].srl)

            // then
            assertEquals(User(userEntities[0]), actualUser)
        }

        @Test
        @DisplayName("유효하지 않은 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            userRepositoryMock.findById()

            // when & then
            assertThrows<EntityNotFoundException> {
                userService.findBySrl(userEntities[0].srl * -1)
            }
        }
    }

    @Nested
    inner class FindAllTest {
        @Test
        @DisplayName("-, 전체 사용자들을 반환합니다.")
        fun test_10() {
            // given
            userRepositoryMock.findAll()

            // when
            val actualUsers: List<User> = userService.findAll()

            // then
            assertEquals(userEntities.map { User(it) }, actualUsers)
        }
    }

    @Nested
    inner class GetRolesBySrlTest {
        @Test
        @DisplayName("유효한 srl이 주어졌을 때, 해당 사용자의 역할들을 반환합니다.")
        fun test_10() {
            // given
            val givenRole: RoleEntity = RoleEntity(name = "ROLE-0").commit(srl = 1L)
            userEntities[0].roleRelations.add(RoleUserRelationEntity(role = givenRole, user = userEntities[0]).commit())
            userRepositoryMock.findByIdOrNullFetchRole()

            // when
            val actualRoles: List<Role> = userService.getRolesBySrl(userEntities[0].srl)

            // then
            assertEquals(listOf(Role(role = givenRole)), actualRoles)
        }

        @Test
        @DisplayName("유효하지 않은 srl이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            userRepositoryMock.findByIdOrNullFetchRole()

            // when & then
            assertThrows<EntityNotFoundException> {
                userService.getRolesBySrl(userEntities[0].srl * -1)
            }
        }
    }

    private val signEntity = SignEntity(username = "username-0", password = "encoded-0").commit(srl = 1L)
    private val userEntities = listOf(
        UserEntity(sign = signEntity, name = "user-0", email = "user-0@example.com").commit(srl = 1L)
            .also { signEntity.user = it }
    )
    private val userRepositoryMock = UserRepositoryMock(userRepository, userEntities)

    private fun setSign() {
        whenever { signRepository.findByUsernameFetchUser(signEntity.username) } answer { signEntity }
    }

}
