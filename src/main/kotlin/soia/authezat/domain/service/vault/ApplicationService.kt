package soia.authezat.domain.service.vault

interface ApplicationService {

    fun create(name: String, usernames: List<String>, token: String)

    fun list(token: String): List<String>

    fun delete(name: String, token: String)

}