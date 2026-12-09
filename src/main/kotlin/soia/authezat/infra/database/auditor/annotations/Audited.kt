package soia.authezat.infra.database.auditor.annotations

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Audited(
    val required: Boolean = true,
    val headerName: String = "X-Audited-By",
)