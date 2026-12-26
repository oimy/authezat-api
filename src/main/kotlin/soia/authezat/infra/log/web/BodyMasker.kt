package soia.authezat.infra.log.web

import org.springframework.core.io.Resource
import org.springframework.stereotype.Component
import soia.authezat.infra.log.annotations.Masked
import tools.jackson.core.JsonGenerator
import tools.jackson.databind.AnnotationIntrospector
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.cfg.MapperConfig
import tools.jackson.databind.introspect.Annotated
import tools.jackson.databind.introspect.NopAnnotationIntrospector
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.ser.std.StdSerializer

const val MASK = "***"

/**
 * Converts a request or response body to a single-line text whose [Masked] properties are hidden.
 */
@Component
class BodyMasker(jsonMapper: JsonMapper) {

    private val maskingJsonMapper: JsonMapper = jsonMapper.rebuild().run {
        annotationIntrospector(AnnotationIntrospector.pair(MaskedIntrospector, annotationIntrospector())).build()
    }

    fun mask(body: Any): String =
        when (body) {
            is CharSequence -> body.toString().replace("\r", "\\r").replace("\n", "\\n")
            is ByteArray -> "[${body.size} bytes]"
            is Resource -> "[${body.javaClass.simpleName}]"
            // a body that cannot be converted must neither lose the log nor be written unmasked
            else -> runCatching { maskingJsonMapper.writeValueAsString(body) }
                .getOrElse { "[unloggable ${body.javaClass.simpleName}: ${it.javaClass.simpleName}]" }
        }.truncate()

    private fun String.truncate(): String =
        if (length <= MAX_BODY_LENGTH) this
        else take(MAX_BODY_LENGTH) + "...(${length - MAX_BODY_LENGTH} more characters)"

    private object MaskedIntrospector : NopAnnotationIntrospector() {
        private fun readResolve(): Any = MaskedIntrospector

        override fun findSerializer(config: MapperConfig<*>, annotated: Annotated): Any? =
            if (annotated.hasAnnotation(Masked::class.java)) MaskSerializer else null
    }

    private object MaskSerializer : StdSerializer<Any>(Any::class.java) {
        override fun serialize(value: Any, generator: JsonGenerator, context: SerializationContext) {
            generator.writeString(MASK)
        }
    }

    companion object {
        private const val MAX_BODY_LENGTH = 10_000
    }

}
