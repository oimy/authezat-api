package soia.authezat.infra.database.dolphin.network

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface NetworkRuleRepository : JpaRepository<NetworkRuleEntity, Long> {

    @Query(
        """
        select rule.srl
        from network_rule rule
        inner join network_pod source_pod
          on rule.source_pod_srl = source_pod.srl
        inner join network_pod target_pod
          on rule.target_pod_srl = target_pod.srl
        where true
          and not rule.enabled
        order by rule.created_at
        limit 1
        for update skip locked
    """, nativeQuery = true
    )
    fun findSrlByNotEnabledForUpdateSkipLocked(): Long?

    @Query(
        """
        select r
        from NetworkRuleEntity r
        inner join fetch r.sourcePod sp
        inner join fetch r.targetPod tp
        where r.srl = :srl
    """
    )
    fun findBySrlFetch(srl: Long): NetworkRuleEntity?

    @Query(
        """
        select r
        from NetworkRuleEntity r
        inner join fetch r.sourcePod sp
        inner join fetch r.targetPod tp
    """
    )
    fun findAllFetch(): List<NetworkRuleEntity>

}