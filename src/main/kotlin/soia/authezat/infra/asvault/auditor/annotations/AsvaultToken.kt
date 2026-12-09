package soia.authezat.infra.asvault.auditor.annotations


@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class AsvaultToken(
    val headerName: String = "X-Vault-Token",
)