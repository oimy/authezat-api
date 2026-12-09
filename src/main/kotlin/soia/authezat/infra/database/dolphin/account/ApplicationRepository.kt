package soia.authezat.infra.database.dolphin.account

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface ApplicationRepository : JpaRepository<ApplicationEntity, Long> {

    fun findByName(name: String): ApplicationEntity?

    @Query(
        """
        select a
        from ApplicationEntity a
        where a.name = :name
        and (a.firstKey = :key or a.secondKey = :key)
    """
    )
    fun findByNameAndKey(name: String, key: String): ApplicationEntity?

}