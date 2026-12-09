package soia.authezat.app.controller.vault.payloads

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class ApplicationApproleCreatePayload(
    @field:NotEmpty
    val usernames: List<String>,
)