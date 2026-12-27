package soia.authezat.infra.database.dolphin.network

import org.springframework.data.jpa.repository.JpaRepository

interface NetworkPodRepository : JpaRepository<NetworkPodEntity, Long>