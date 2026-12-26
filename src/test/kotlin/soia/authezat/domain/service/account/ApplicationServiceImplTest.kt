package soia.authezat.domain.service.account

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.*
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.account.values.Application
import soia.authezat.infra.database.dolphin.account.ApplicationEntity
import soia.authezat.infra.database.dolphin.account.ApplicationRepository
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

@ExtendWith(MockitoExtension::class)
@TestMethodOrder(MethodOrderer.Default::class)
class ApplicationServiceImplTest(
    @param:Mock private val applicationRepository: ApplicationRepository,
) {
    private val applicationService: ApplicationService = ApplicationServiceImpl(
        applicationRepository = applicationRepository
    )

    @Nested
    inner class SaveTest {
        @Test
        @DisplayName("이름이 주어졌을 때, 서로 다른 두 개의 키를 가진 애플리케이션을 저장합니다.")
        fun test_10() {
            // given
            whenever { applicationRepository.save(any<ApplicationEntity>()) } answer { invocation ->
                captureFirst<ApplicationEntity>().answer(invocation).commit(srl = 2L)
            }

            // when
            val actualApplication: Application = applicationService.save(name = "application-1")

            // then
            val expectKeyLength = 64
            assertEquals("application-1", actualApplication.name)
            assertEquals(expectKeyLength, actualApplication.firstKey.length)
            assertEquals(expectKeyLength, actualApplication.secondKey.length)
            assertNotEquals(actualApplication.firstKey, actualApplication.secondKey)
        }
    }

    @Nested
    inner class FindByNameAndKeyOrNullTest {
        @Test
        @DisplayName("일치하는 이름과 키가 주어졌을 때, 해당 애플리케이션을 반환합니다.")
        fun test_10() {
            // given
            whenever {
                applicationRepository.findByNameAndKey(applicationEntity.name, applicationEntity.firstKey)
            } answer { applicationEntity }

            // when
            val actualApplication: Application? =
                applicationService.findByNameAndKeyOrNull(applicationEntity.name, applicationEntity.firstKey)

            // then
            assertEquals(Application(applicationEntity), actualApplication)
        }

        @Test
        @DisplayName("일치하지 않는 키가 주어졌을 때, null을 반환합니다.")
        fun test_20() {
            // when
            val actualApplication: Application? =
                applicationService.findByNameAndKeyOrNull(applicationEntity.name, key = "unknown")

            // then
            assertNull(actualApplication)
        }
    }

    @Nested
    inner class RotateTest {
        @Test
        @DisplayName("첫 번째 키가 주어졌을 때, 첫 번째 키만 새로 발급합니다.")
        fun test_10() {
            // given
            setApplication()

            // when
            val actualApplication: Application = applicationService.rotate(applicationEntity.name, key = "first-key-0")

            // then
            assertNotEquals("first-key-0", actualApplication.firstKey)
            assertEquals("second-key-0", actualApplication.secondKey)
            assertEquals(Application(applicationEntity), actualApplication)
        }

        @Test
        @DisplayName("두 번째 키가 주어졌을 때, 두 번째 키만 새로 발급합니다.")
        fun test_20() {
            // given
            setApplication()

            // when
            val actualApplication: Application = applicationService.rotate(applicationEntity.name, key = "second-key-0")

            // then
            assertEquals("first-key-0", actualApplication.firstKey)
            assertNotEquals("second-key-0", actualApplication.secondKey)
            assertEquals(Application(applicationEntity), actualApplication)
        }

        @Test
        @DisplayName("일치하지 않는 키가 주어졌을 때, 키를 변경하지 않고 IllegalArgumentException을 일으킵니다.")
        fun test_30() {
            // given
            setApplication()

            // when & then
            assertThrows<IllegalArgumentException> {
                applicationService.rotate(applicationEntity.name, key = "unknown")
            }
            assertEquals("first-key-0", applicationEntity.firstKey)
            assertEquals("second-key-0", applicationEntity.secondKey)
        }

        @Test
        @DisplayName("존재하지 않는 이름이 주어졌을 때, EntityNotFoundException을 일으킵니다.")
        fun test_40() {
            // when & then
            assertThrows<EntityNotFoundException> {
                applicationService.rotate(name = "unknown", key = "first-key-0")
            }
        }
    }

    private val applicationEntity = ApplicationEntity(
        name = "application-0",
        firstKey = "first-key-0",
        secondKey = "second-key-0"
    ).commit(srl = 1L)

    private fun setApplication() {
        whenever { applicationRepository.findByName(applicationEntity.name) } answer { applicationEntity }
    }

}
