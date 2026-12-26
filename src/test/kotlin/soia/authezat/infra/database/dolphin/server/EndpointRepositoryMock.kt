package soia.authezat.infra.database.dolphin.server

import org.mockito.ArgumentMatchers.anyLong
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.capture
import soia.authezat.captureFirst
import soia.authezat.mock.repository.CrudRepositoryMock
import soia.authezat.whenever
import java.time.LocalDateTime

class EndpointRepositoryMock(
    override val repository: EndpointRepository,
    override val entities: Collection<EndpointEntity>
) :
    CrudRepositoryMock<EndpointEntity>(repository, entities) {

    fun findAllByServerFetchRole() {
        whenever {
            repository.findAllByServerFetchRole(any())
        } answer { invocation ->
            val capturedServerEntity: ServerEntity = capture<ServerEntity>(position = 0).answer(invocation)
            this.entities.filter { it.server.srl == capturedServerEntity.srl }
        }
    }

    fun findAllByModifiedAtGreaterThenFetchRole() {
        whenever {
            repository.findAllByModifiedAtGreaterThenFetchRole(any())
        } answer { invocation ->
            val capturedModifiedAt: LocalDateTime = captureFirst<LocalDateTime>().answer(invocation)
            this.entities.filter { it.modifiedAt > capturedModifiedAt }
        }
    }

    fun findByIdOrNullFetchRole() {
        whenever {
            repository.findByIdOrNullFetchRole(anyLong())
        } answer { invocation ->
            val capturedSrl: Long = captureFirst<Long>().answer(invocation)
            this.entities.firstOrNull { it.srl == capturedSrl }
        }
    }

}