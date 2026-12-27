package soia.authezat.infra.database.dolphin.network

import org.springframework.data.jpa.repository.JpaRepository

interface NetworkRuleApplyJobRepository : JpaRepository<NetworkRuleApplyJobEntity, Long>