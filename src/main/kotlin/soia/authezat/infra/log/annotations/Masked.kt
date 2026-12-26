package soia.authezat.infra.log.annotations

/**
 * Hides a sensitive value in web logs. The actual request and response are not affected.
 *
 * - on a payload property: masked wherever the payload is logged, including nested payloads
 * - on a controller parameter: masks `@RequestParam`, `@PathVariable` and `@RequestBody` values
 */
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.PROPERTY_GETTER)
@Retention(AnnotationRetention.RUNTIME)
annotation class Masked
