package soia.authezat.app.controller.vault.payloads

data class UserpassLoginPayload(
    val username: String,
    val password: String,
)