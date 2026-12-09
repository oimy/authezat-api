package soia.authezat.infra.asvault.apis.auth

data class AsvaultUserpassListResponse(
    val data: UserNameList,
) {
    data class UserNameList(
        val keys: List<String>,
    )
}