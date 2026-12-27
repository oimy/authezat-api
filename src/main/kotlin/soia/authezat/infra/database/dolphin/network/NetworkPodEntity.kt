package soia.authezat.infra.database.dolphin.network

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import soia.authezat.infra.database.dolphin.base.BaseEntity

@Entity
@Table(name = "network_pod")
class NetworkPodEntity(
    var name: String,

    var namespace: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "label_map", columnDefinition = "json")
    var labelMap: Map<String, String>,

    @JdbcTypeCode(SqlTypes.JSON)
    var ports: List<Int> = emptyList(),
) :
    BaseEntity()