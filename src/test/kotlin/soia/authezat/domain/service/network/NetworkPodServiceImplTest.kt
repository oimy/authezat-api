package soia.authezat.domain.service.network

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.domain.service.network.values.NetworkPod
import soia.authezat.infra.database.dolphin.network.NetworkPodEntity
import soia.authezat.infra.database.dolphin.network.NetworkPodRepository
import soia.authezat.mock.utils.commit
import soia.authezat.whenever
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
class NetworkPodServiceImplTest(
    @param:Mock private val networkPodRepository: NetworkPodRepository,
) {
    private val networkPodService: NetworkPodService = NetworkPodServiceImpl(
        networkPodRepository = networkPodRepository
    )

    @Nested
    inner class SaveTest {
        @Test
        @DisplayName("파드 정보가 주어졌을 때, 주어진 값 그대로 파드를 저장합니다.")
        fun test_10() {
            // given
            val savedPods = mutableListOf<NetworkPodEntity>()
            whenever { networkPodRepository.save(any<NetworkPodEntity>()) } answer { invocation ->
                captureFirst<NetworkPodEntity>().answer(invocation).also { savedPods.add(it) }
            }

            // when
            networkPodService.save(
                name = "pod-1",
                namespace = "namespace-1",
                labelMap = mapOf("app" to "pod-1"),
                ports = listOf(8080, 8081)
            )

            // then
            val actualPod: NetworkPodEntity = savedPods.single()
            assertEquals("pod-1", actualPod.name)
            assertEquals("namespace-1", actualPod.namespace)
            assertEquals(mapOf("app" to "pod-1"), actualPod.labelMap)
            assertEquals(listOf(8080, 8081), actualPod.ports)
        }
    }

    @Nested
    inner class FindAllTest {
        @Test
        @DisplayName("저장된 파드가 있을 때, 전체 파드를 반환합니다.")
        fun test_10() {
            // given
            val podEntities = listOf(
                NetworkPodEntity("pod-0", "namespace-0", mapOf("app" to "pod-0"), listOf(80)).commit(srl = 1L),
                NetworkPodEntity("pod-1", "namespace-1", emptyMap()).commit(srl = 2L),
            )
            whenever { networkPodRepository.findAll() } answer { podEntities }

            // when
            val actualPods: List<NetworkPod> = networkPodService.findAll()

            // then
            assertEquals(podEntities.map { NetworkPod(it) }, actualPods)
        }
    }

}
