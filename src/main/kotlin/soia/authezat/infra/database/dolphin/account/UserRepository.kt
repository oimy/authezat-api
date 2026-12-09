package soia.authezat.infra.database.dolphin.account

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface UserRepository : JpaRepository<UserEntity, Long> {

    @Query(
        """
        select u 
        from UserEntity u 
        left join fetch u.sessions 
        where u.srl = :srl
        """
    )
    fun findByIdOrNullFetchSession(srl: Long): UserEntity?

    @Query(
        """
        select u 
        from UserEntity u 
        left join fetch u.roleRelations rr 
        left join fetch rr.role 
        where u.srl = :srl
        """
    )
    fun findByIdOrNullFetchRole(srl: Long): UserEntity?

    fun findByUuid(uuid: UUID): UserEntity?

}