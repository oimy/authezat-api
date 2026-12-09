package soia.authezat.domain.service.account

import jakarta.persistence.EntityNotFoundException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import soia.authezat.domain.service.access.values.Role
import soia.authezat.domain.service.account.values.User
import soia.authezat.infra.database.dolphin.account.SignEntity
import soia.authezat.infra.database.dolphin.account.SignRepository
import soia.authezat.infra.database.dolphin.account.UserEntity
import soia.authezat.infra.database.dolphin.account.UserRepository

@Service(value = "accountUserService")
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val signRepository: SignRepository,
    private val passwordEncoder: PasswordEncoder,
) :
    UserService {

    @Transactional
    override fun save(name: String, email: String, username: String, password: String) {
        val encodedPassword: String = passwordEncoder.encode(password)
            ?: throw RuntimeException("failed to encode password")
        val signEntity = SignEntity(username = username, password = encodedPassword)
        val userEntity = UserEntity(sign = signEntity, name = name, email = email)
        signEntity.user = userEntity
        userRepository.save(userEntity)
    }

    @Transactional
    override fun modify(srl: Long, name: String, email: String) {
        val userEntity: UserEntity = userRepository.findByIdOrNull(srl)
            ?: throw EntityNotFoundException()

        userEntity.name = name
        userEntity.email = email
    }

    @Transactional(readOnly = true)
    override fun getByUsernameAndPassword(username: String, password: String): User {
        val signEntity: SignEntity = signRepository.findByUsernameFetchUser(username = username)
            ?: throw EntityNotFoundException()
        check(passwordEncoder.matches(password, signEntity.password))

        return User(signEntity.user)
    }

    @Transactional(readOnly = true)
    override fun findBySrl(srl: Long): User =
        userRepository.findByIdOrNull(srl)?.let { User(it) }
            ?: throw EntityNotFoundException()

    @Transactional(readOnly = true)
    override fun findAll(): List<User> =
        userRepository.findAll().map { User(it) }

    @Transactional(readOnly = true)
    override fun getRolesBySrl(srl: Long): List<Role> =
        userRepository.findByIdOrNullFetchRole(srl)?.let { user -> user.roleRelations.map { Role(role = it.role) } }
            ?: throw EntityNotFoundException()

}