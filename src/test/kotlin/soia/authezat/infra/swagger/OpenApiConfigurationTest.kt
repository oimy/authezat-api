package soia.authezat.infra.swagger

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springdoc.core.utils.SpringDocAnnotationsUtils
import org.springframework.core.MethodParameter
import soia.authezat.infra.database.auditor.annotations.AuditedBy
import java.util.UUID
import kotlin.reflect.jvm.javaMethod
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OpenApiConfigurationTest {

    @Test
    @DisplayName("AuditedBy가 붙은 파라미터만 API 문서에서 제외합니다.")
    fun ignoreAuditedBy() {
        OpenApiConfiguration()

        val method = requireNotNull(::handle.javaMethod)
        assertTrue(SpringDocAnnotationsUtils.isAnnotationToIgnore(MethodParameter(method, 0)))
        assertFalse(SpringDocAnnotationsUtils.isAnnotationToIgnore(MethodParameter(method, 1)))
    }

    @Suppress("unused")
    private fun handle(@AuditedBy auditor: UUID, name: String) = Unit

}
