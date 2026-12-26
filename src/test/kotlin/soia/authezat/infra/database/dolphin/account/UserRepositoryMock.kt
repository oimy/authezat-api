package soia.authezat.infra.database.dolphin.account

import org.mockito.ArgumentMatchers.anyLong
import soia.authezat.answer
import soia.authezat.any
import soia.authezat.captureFirst
import soia.authezat.mock.repository.CrudRepositoryMock
import soia.authezat.whenever
import java.util.UUID

class UserRepositoryMock(
    override val repository: UserRepository,
    override val entities: Collection<UserEntity>
) :
    CrudRepositoryMock<UserEntity>(repository, entities) {

    fun findByUuid() {
        whenever {
            repository.findByUuid(any())
        } answer { invocation ->
            val capturedUuid: UUID = captureFirst<UUID>().answer(invocation)
            this.entities.firstOrNull { it.uuid == capturedUuid }
        }
    }

    fun findByIdOrNullFetchSession() {
        whenever {
            repository.findByIdOrNullFetchSession(anyLong())
        } answer { invocation ->
            val capturedSrl: Long = captureFirst<Long>().answer(invocation)
            this.entities.firstOrNull { it.srl == capturedSrl }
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
