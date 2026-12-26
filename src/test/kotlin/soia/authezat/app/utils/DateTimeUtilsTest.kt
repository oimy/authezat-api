package soia.authezat.app.utils

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals

class DateTimeUtilsTest {

    @Test
    @DisplayName("오프셋이 있는 시각이 주어졌을 때, UTC 기준의 LocalDateTime으로 변환합니다.")
    fun asLocal() {
        val given = OffsetDateTime.of(2026, 1, 1, 9, 0, 0, 0, ZoneOffset.ofHours(9))

        assertEquals(LocalDateTime.of(2026, 1, 1, 0, 0), given.asLocal())
    }

    @Test
    @DisplayName("UTC 기준의 LocalDateTime과 시간대가 주어졌을 때, 해당 시간대의 OffsetDateTime으로 변환합니다.")
    fun asOffset() {
        val given = LocalDateTime.of(2026, 1, 1, 0, 0)

        val expect = OffsetDateTime.of(2026, 1, 1, 9, 0, 0, 0, ZoneOffset.ofHours(9))
        assertEquals(expect, given.asOffset(ZoneId.of("Asia/Seoul")))
    }

    @Test
    @DisplayName("시간대가 주어지지 않았을 때, 시스템 시간대를 사용합니다.")
    fun asOffsetWithDefaultZone() {
        val given = LocalDateTime.of(2026, 1, 1, 0, 0)

        assertEquals(given.asOffset(ZoneId.systemDefault()), given.asOffset())
        assertEquals(given, given.asOffset().asLocal())
    }

}
