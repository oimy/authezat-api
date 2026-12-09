package soia.authezat.domain.service.session.utils

fun interface StringGenerator {

    fun generate(length: Int): String

}