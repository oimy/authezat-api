package soia.authezat.domain.service.session

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.session.values.Session
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository
import soia.authezat.infra.database.dolphin.account.UserRepositoryMock
import soia.authezat.infra.database.dolphin.session.SessionEntity
import soia.authezat.infra.database.dolphin.session.SessionRepository
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import java.time.LocalDateTime
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.Default::class)
class SessionServiceImplTest(
    @param:Mock private val sessionRepository: SessionRepository,
    @param:Mock private val userRepository: UserRepository,
) {
    private val sessionService: SessionService = SessionServiceImpl(
        sessionRepository = sessionRepository,
        userRepository = userRepository
    )

    @Nested
    inner class ClearAndSaveTest {
        @Test
        @DisplayName("기존 세션이 있는 사용자가 주어졌을 때, 기존 세션을 먼저 지우고 새로운 세션만 남깁니다.")
        fun test_10() {
            // given
            val givenUser: UserEntity = userEntities[0]
            val givenExpiredAt: LocalDateTime = LocalDateTime.now().plusDays(1)
            val savedSessions = mutableListOf<SessionEntity>()
            userRepositoryMock.findByIdOrNullFetchSession()
            whenever { sessionRepository.save(any<SessionEntity>()) } answer { invocation ->
                // the previous sessions must already be gone when the new one is saved
                assertEquals(emptyList(), givenUser.sessions)
                captureFirst<SessionEntity>().answer(invocation).commit(srl = 2L).also { savedSessions.add(it) }
            }

            // when
            val actualSession: Session = sessionService.clearAndSave(givenUser.srl, expiredAt = givenExpiredAt)

            // then
            val expectKeyLength = 64
            val savedSession: SessionEntity = savedSessions.single()
            assertEquals(Session(savedSession), actualSession)
            assertEquals(givenUser.srl, actualSession.userSrl)
            assertEquals(givenExpiredAt, actualSession.expiredAt)
            assertEquals(expectKeyLength, actualSession.sessionKey.length)
            assertEquals(listOf(savedSession), givenUser.sessions)
            inOrder(userRepository, sessionRepository).run {
                verify(userRepository).save(givenUser)
                verify(userRepository).flush()
                verify(sessionRepository).save(savedSession)
            }
        }

        @Test
        @DisplayName("유효하지 않은 사용자 srl이 주어졌을 때, 저장하지 않고 EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // given
            userRepositoryMock.findByIdOrNullFetchSession()

            // when & then
            assertThrows<EntityNotFoundException> {
                sessionService.clearAndSave(userEntities[0].srl * -1, expiredAt = LocalDateTime.now())
            }
            verifyNoInteractions(sessionRepository)
        }
    }

    @Nested
    inner class FindBySessionKeyTest {
        @Test
        @DisplayName("유효한 세션 키가 주어졌을 때, 해당 세션을 반환합니다.")
        fun test_10() {
            // given
            whenever { sessionRepository.findBySessionKey(sessionEntity.sessionKey) } answer { sessionEntity }

            // when
            val actualSession: Session = sessionService.findBySessionKey(sessionEntity.sessionKey)

            // then
            assertEquals(Session(sessionEntity), actualSession)
        }

        @Test
        @DisplayName("존재하지 않는 세션 키가 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                sessionService.findBySessionKey("unknown")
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
    private val sessionEntity = SessionEntity(
        user = userEntities[0],
        sessionKey = "session-key-0",
        expiredAt = LocalDateTime.now()
    ).commit(srl = 1L).also { userEntities[0].sessions.add(it) }

}
