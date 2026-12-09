package soia.authezat.domain.service.access

import soia.authezat.domain.service.access.values.Role
import java.util.*

interface RoleService {

    fun save(name: String, createdBy: UUID)

    fun findAll(): List<Role>

    fun findAll(accessedBy: UUID): List<Role>

    fun findAllByUserSrl(userSrl: Long): List<Role>

    fun findAllByApplicationSrl(applicationSrl: Long): List<Role>

}