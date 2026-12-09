package soia.authezat.infra.database.dolphin.account

import jakarta.persistence.Entity
import jakarta.persistence.Table
import soia.authezat.infra.database.dolphin.base.BaseEntity
import java.util.*

@Entity
@Table(name = "application")
class ApplicationEntity(
    val uuid: UUID = UUID.randomUUID(),

    var name: String,

    var firstKey: String,

    var secondKey: String,
) :
    BaseEntity()