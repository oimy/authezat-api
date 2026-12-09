package soia.authezat.domain.service.account

import soia.authezat.domain.service.account.values.Application

interface ApplicationService {

    fun save(name: String): Application

    fun findByNameAndKeyOrNull(name: String, key: String): Application?

    fun rotate(name: String, key: String): Application

}