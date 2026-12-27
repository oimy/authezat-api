package soia.authezat.infra.database.dolphin.access

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import soia.authezat.infra.database.dolphin.server.ServerEntity
import java.util.*

interface RoleServerRelationRepository : JpaRepository<RoleServerRelationEntity, Long> {

    @Query(
        """
        select count(1) > 0
        from RoleServerRelationEntity rsr
        inner join rsr.role r
        inner join r.userRelations ur
        inner join ur.user u
        where u.uuid = :uuid
          and rsr.server = :server
    """
    )
    fun existsByServerAndUserUuid(server: ServerEntity, uuid: UUID): Boolean

}