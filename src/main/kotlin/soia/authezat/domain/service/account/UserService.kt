package soia.authezat.domain.service.account

import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.account.values.User
import java.util.UUID

interface UserService {

    fun save(name: String, email: String, username: String, password: String)

    fun modify(srl: Long, name: String, email: String)

    fun getByUsernameAndPassword(username: String, password: String): User

    fun findBySrl(srl: Long): User

    fun findAll(): List<User>

    fun getRolesBySrl(srl: Long): List<Role>

}