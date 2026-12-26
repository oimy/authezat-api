package soia.authezat.infra.database.dolphin.access

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.server.ServerEntity
import java.util.*

interface RoleRepository : JpaRepository<RoleEntity, Long> {

    @Query(
        """
        select count(1) > 0
        from RoleEntity r
        inner join r.userRelations ur
        inner join r.serverRelations sr
        where ur.user = :user 
          and sr.server = :server
    """
    )
    fun existsByUserAndServer(user: UserEntity, server: ServerEntity): Boolean

    @Query(
        """
        select count(1) > 0
        from RoleEntity r
        inner join r.userRelations ur
        inner join ur.user u
        where u.uuid = :uuid
          and r.srl = :srl
    """
    )
    fun existsBySrlAndUserUuid(srl: Long, uuid: UUID): Boolean

    @Query(
        """
        select count(1) > 0
        from RoleEntity r
        inner join r.userRelations ur
        inner join ur.user u
        inner join r.serverRelations sr
        where u.uuid = :uuid 
          and sr.server = :server
    """
    )
    fun existsByServerAndUserUuid(server: ServerEntity, uuid: UUID): Boolean

    @Query(
        """
        select r
        from RoleEntity r
        inner join r.userRelations ur
        inner join ur.user u
        where u.uuid = :uuid
    """
    )
    fun findAllByUserUuid(uuid: UUID): List<RoleEntity>

    @Query(
        """
        select r
        from RoleEntity r
        inner join r.userRelations ur
        inner join ur.user u
        where u.srl = :userSrl
    """
    )
    fun findAllByUserSrl(userSrl: Long): List<RoleEntity>

    @Query(
        """
        select r
        from RoleEntity r
        inner join r.applicationRelations ar
        inner join ar.application a
        where a.srl = :applicationSrl
    """
    )
    fun findAllByApplicationSrl(applicationSrl: Long): List<RoleEntity>

    fun findByName(name: String): RoleEntity?

}