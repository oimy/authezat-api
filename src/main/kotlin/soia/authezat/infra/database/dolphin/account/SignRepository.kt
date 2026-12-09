package soia.authezat.infra.database.dolphin.account

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface SignRepository : JpaRepository<SignEntity, Long> {

    @Query(
        """
        select s
        from SignEntity s
        join fetch s.user
        where s.username = :username
    """
    )
    fun findByUsernameFetchUser(username: String): SignEntity?

}