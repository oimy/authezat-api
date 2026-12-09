package soia.authezat.infra.asvault.apis.sys

data class AsvaultPolicyRecord(
    val path: String,
    val capabilities: List<AsvaultPolicyCapability>,
    val options: Map<String, Any> = mapOf(),
) {

    fun toHcl(): String {
        val capabilityExpression = capabilities.joinToString(separator = ", ") { "\"" + it.expression + "\"" }
        val capabilityLine = "    capabilities = [$capabilityExpression]"
        val optionLines = options.entries.map { (key, value) -> "    $key = \"$value\"" }
        val bodyLines = (listOf(capabilityLine) + optionLines).joinToString(separator = "\n")

        return """
            |path "$path" {
            |$bodyLines
            |}
        """.trimMargin()
    }

}