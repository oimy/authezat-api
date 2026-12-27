package soia.authezat.infra.database.dolphin.network

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import soia.authezat.infra.database.dolphin.base.BaseEntity

/**
 * CREATE TABLE authezat.network_pod
 * (
 *     srl         bigint      NOT NULL COMMENT 'primary key' AUTO_INCREMENT,
 *     name        varchar(64) NOT NULL COMMENT 'name',
 *     namespace   varchar(64) NOT NULL COMMENT 'namespace',
 *     label_map   json        NOT NULL COMMENT 'label map',
 *     ports       json        NOT NULL COMMENT 'ports',
 *     created_by  binary(16)  NOT NULL COMMENT 'who created',
 *     created_at  datetime(6) NOT NULL COMMENT 'when created',
 *     modified_by binary(16)  NOT NULL COMMENT 'who modified',
 *     modified_at datetime(6) NOT NULL COMMENT 'when modified',
 *     PRIMARY KEY (srl),
 *     UNIQUE KEY uk1 (name, namespace)
 * ) COMMENT = 'network identifier' AUTO_INCREMENT = 1
 * ;
 */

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