package soia.authezat.app.utils

import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset

private val DEFAULT_ZONE_ID: ZoneId = ZoneId.systemDefault()

fun OffsetDateTime.asLocal(): LocalDateTime =
    this.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime()

fun LocalDateTime.asOffset(zoneId: ZoneId = DEFAULT_ZONE_ID): OffsetDateTime =
    this.atOffset(ZoneOffset.UTC).atZoneSameInstant(zoneId).toOffsetDateTime()