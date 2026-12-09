package soia.authezat.domain.service.account.values

import soia.authezat.domain.service.base.BaseValue
import soia.authezat.infra.database.dolphin.account.ApplicationEntity
import java.time.LocalDateTime
import java.util.*

data class Application(
    val uuid: UUID,
    val name: String,
    val firstKey: String,
    val secondKey: String,

    override val srl: Long,
    override val createdBy: UUID,
    override val createdAt: LocalDateTime,
    override val modifiedBy: UUID,
    override val modifiedAt: LocalDateTime,
) :
    BaseValue {

    constructor(application: ApplicationEntity) : this(
        uuid = application.uuid,
        name = application.name,
        firstKey = application.firstKey,
        secondKey = application.secondKey,

        srl = application.srl,
        createdBy = application.createdBy,
        createdAt = application.createdAt,
        modifiedBy = application.modifiedBy,
        modifiedAt = application.modifiedAt
    )

}