package soia.authezat.domain.service.session.utils

class RandomStringGenerator : StringGenerator {

    companion object {
        private const val MATERIAL_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
                "abcdefghijklmnopqrstuvwxyz" +
                "0123456789"
    }

    override fun generate(length: Int): String =
        buildString(length) {
            repeat(length) {
                this.append(MATERIAL_CHARACTERS.random())
            }
        }

}