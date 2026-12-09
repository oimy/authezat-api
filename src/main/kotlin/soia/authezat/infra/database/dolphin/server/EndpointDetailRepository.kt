package soia.authezat.infra.database.dolphin.server

import org.springframework.data.jpa.repository.JpaRepository

interface EndpointDetailRepository : JpaRepository<EndpointDetailEntity, Long> {

    fun findByEndpoint(endpoint: EndpointEntity): EndpointDetailEntity?

}