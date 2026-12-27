package soia.authezat.domain.service.network

import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.network.values.NetworkRuleFetch
import soia.authezat.infra.database.dolphin.network.NetworkPodEntity
import soia.authezat.infra.database.dolphin.network.NetworkPodRepository
import soia.authezat.infra.database.dolphin.network.NetworkRuleEntity
import soia.authezat.infra.database.dolphin.network.NetworkRuleRepository
import soia.authezat.infra.database.dolphin.network.enums.NetworkProtocol
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@ExtendWith(MockitoExtension::class)
class NetworkRuleServiceImplTest(
    @param:Mock private val networkPodRepository: NetworkPodRepository,
    @param:Mock private val networkRuleRepository: NetworkRuleRepository,
) {
    private val networkRuleService: NetworkRuleService = NetworkRuleServiceImpl(
        networkPodRepository = networkPodRepository,
        networkRuleRepository = networkRuleRepository
    )

    @Nested
    inner class SaveTest {
        @Test
        @DisplayName("존재하는 두 파드가 주어졌을 때, 두 파드를 연결하는 비활성 규칙을 저장합니다.")
        fun test_10() {
            // given
            setPod(sourcePodEntity)
            setPod(targetPodEntity)
            val savedRules = mutableListOf<NetworkRuleEntity>()
            whenever { networkRuleRepository.save(any<NetworkRuleEntity>()) } answer { invocation ->
                captureFirst<NetworkRuleEntity>().answer(invocation).also { savedRules.add(it) }
            }

            // when
            networkRuleService.save(sourcePodSrl = 1L, targetPodSrl = 2L, protocol = NetworkProtocol.TCP, port = 65535u)

            // then
            val actualRule: NetworkRuleEntity = savedRules.single()
            assertSame(sourcePodEntity, actualRule.sourcePod)
            assertSame(targetPodEntity, actualRule.targetPod)
            assertEquals(NetworkProtocol.TCP, actualRule.protocol)
            assertEquals(65535.toUShort(), actualRule.port)
            assertFalse(actualRule.enabled)
        }

        @Test
        @DisplayName("존재하지 않는 출발지 파드가 주어졌을 때, 저장하지 않고 EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> {
                networkRuleService.save(sourcePodSrl = 99L, targetPodSrl = 2L, protocol = NetworkProtocol.TCP, port = 80u)
            }
            verifyNoInteractions(networkRuleRepository)
        }

        @Test
        @DisplayName("존재하지 않는 목적지 파드가 주어졌을 때, 저장하지 않고 EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            setPod(sourcePodEntity)

            // when & then
            assertThrows<EntityNotFoundException> {
                networkRuleService.save(sourcePodSrl = 1L, targetPodSrl = 99L, protocol = NetworkProtocol.TCP, port = 80u)
            }
            verifyNoInteractions(networkRuleRepository)
        }
    }

    @Nested
    inner class PollTest {
        @Test
        @DisplayName("비활성 규칙이 있을 때, 해당 규칙을 활성화하고 파드와 함께 반환합니다.")
        fun test_10() {
            // given
            whenever { networkRuleRepository.findSrlByNotEnabledForUpdateSkipLocked() } answer { ruleEntity.srl }
            whenever { networkRuleRepository.findBySrlFetch(ruleEntity.srl) } answer { ruleEntity }

            // when
            val actualRule: NetworkRuleFetch? = networkRuleService.poll()

            // then
            assertEquals(NetworkRuleFetch(ruleEntity), actualRule)
            assertTrue(ruleEntity.enabled)
        }

        @Test
        @DisplayName("비활성 규칙이 없을 때, null을 반환합니다.")
        fun test_20() {
            // given
            whenever { networkRuleRepository.findSrlByNotEnabledForUpdateSkipLocked() } answer { null }

            // when & then
            assertNull(networkRuleService.poll())
        }

        @Test
        @DisplayName("조회된 비활성 규칙을 다시 찾을 수 없을 때, EntityNotFoundException을 일으킵니다.")
        fun test_30() {
            // given
            whenever { networkRuleRepository.findSrlByNotEnabledForUpdateSkipLocked() } answer { 99L }

            // when & then
            assertThrows<EntityNotFoundException> { networkRuleService.poll() }
        }
    }

    @Nested
    inner class FindAllTest {
        @Test
        @DisplayName("저장된 규칙이 있을 때, 전체 규칙을 파드와 함께 반환합니다.")
        fun test_10() {
            // given
            whenever { networkRuleRepository.findAllFetch() } answer { listOf(ruleEntity) }

            // when
            val actualRules: List<NetworkRuleFetch> = networkRuleService.findAll()

            // then
            assertEquals(listOf(NetworkRuleFetch(ruleEntity)), actualRules)
        }
    }

    @Nested
    inner class DeleteTest {
        @Test
        @DisplayName("존재하는 규칙이 주어졌을 때, 해당 규칙을 삭제합니다.")
        fun test_10() {
            // given
            whenever { networkRuleRepository.findById(ruleEntity.srl) } answer { Optional.of(ruleEntity) }

            // when
            networkRuleService.delete(srl = ruleEntity.srl)

            // then
            verify(networkRuleRepository).delete(ruleEntity)
        }

        @Test
        @DisplayName("존재하지 않는 규칙이 주어졌을 때, 삭제하지 않고 EntityNotFoundException을 일으킵니다.")
        fun test_20() {
            // when & then
            assertThrows<EntityNotFoundException> { networkRuleService.delete(srl = 99L) }
            verify(networkRuleRepository, never()).delete(any<NetworkRuleEntity>())
        }
    }

    private val sourcePodEntity =
        NetworkPodEntity("source", "namespace-0", mapOf("app" to "source"), listOf(8080)).commit(srl = 1L)
    private val targetPodEntity =
        NetworkPodEntity("target", "namespace-0", mapOf("app" to "target"), listOf(9090)).commit(srl = 2L)
    private val ruleEntity =
        NetworkRuleEntity(sourcePod = sourcePodEntity, targetPod = targetPodEntity, port = 9090u).commit(srl = 3L)

    private fun setPod(podEntity: NetworkPodEntity) {
        whenever { networkPodRepository.findById(podEntity.srl) } answer { Optional.of(podEntity) }
    }

}
