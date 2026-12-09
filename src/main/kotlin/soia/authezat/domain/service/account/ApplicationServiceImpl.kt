package soia.authezat.domain.service.account

import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import soia.authezat.domain.service.account.values.Application
import soia.authezat.domain.service.session.utils.RandomStringGenerator
import soia.authezat.infra.database.dolphin.account.ApplicationEntity
import soia.authezat.infra.database.dolphin.account.ApplicationRepository

@Service
class ApplicationServiceImpl(
    private val applicationRepository: ApplicationRepository,
) :
    ApplicationService {

    companion object {
        private val CLIENT_KEY_GENERATOR = RandomStringGenerator()
        private const val SESSION_KEY_LENGTH = 64
    }

    @Transactional
    override fun save(name: String): Application {
        val firstClientKey: String = CLIENT_KEY_GENERATOR.generate(SESSION_KEY_LENGTH)
        val secondClientKey: String = CLIENT_KEY_GENERATOR.generate(SESSION_KEY_LENGTH)
        val client = ApplicationEntity(name = name, firstKey = firstClientKey, secondKey = secondClientKey)

        return Application(applicationRepository.save(client))
    }

    @Transactional(readOnly = true)
    override fun findByNameAndKeyOrNull(name: String, key: String): Application? =
        applicationRepository.findByNameAndKey(name = name, key = key)?.let { Application(it) }

    @Transactional
    override fun rotate(name: String, key: String): Application {
        val client: ApplicationEntity = applicationRepository.findByName(name)
            ?: throw EntityNotFoundException()

        if (client.firstKey == key) {
            client.firstKey = CLIENT_KEY_GENERATOR.generate(SESSION_KEY_LENGTH)
        } else if (client.secondKey == key) {
            client.secondKey = CLIENT_KEY_GENERATOR.generate(SESSION_KEY_LENGTH)
        } else {
            throw IllegalArgumentException("invalid key given")
        }
        return Application(client)
    }

}