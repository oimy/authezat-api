package soia.authezat.infra.database.dolphin.access

import org.springframework.data.jpa.repository.JpaRepository

interface RoleApplicationRelationRepository : JpaRepository<RoleApplicationRelationEntity, Long>