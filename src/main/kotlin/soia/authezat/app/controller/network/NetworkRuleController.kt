package soia.authezat.app.controller.network

import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.network.payloads.NetworkRulePayload
import soia.authezat.app.controller.network.payloads.NetworkRuleSavePayload
import soia.authezat.domain.service.network.NetworkRuleService
import soia.authezat.infra.database.auditor.annotations.Audited

@RestController
@RequestMapping("/network/rules")
class NetworkRuleController(
    private val networkRuleService: NetworkRuleService,
) {

    @Operation(summary = "create a network rule", description = "register a rule allowing traffic between two pods")
    @PostMapping
    @Audited
    fun save(@Valid @RequestBody ruleSave: NetworkRuleSavePayload) =
        networkRuleService.save(
            sourcePodSrl = ruleSave.sourcePodSrl,
            targetPodSrl = ruleSave.targetPodSrl,
            protocol = ruleSave.protocol,
            port = ruleSave.port.toUShort()
        )

    @Operation(summary = "find all network rules", description = "find all network rules with their source and target pods")
    @GetMapping
    fun findAll(): List<NetworkRulePayload> =
        networkRuleService.findAll().map { NetworkRulePayload(it) }

    @Operation(summary = "poll a disabled network rule", description = "get the oldest rule not enabled yet, empty if none")
    @GetMapping("/disabled/poll")
    fun pollDisabled(): NetworkRulePayload? =
        networkRuleService.poll()?.let { NetworkRulePayload(it) }

    @Operation(summary = "delete a network rule", description = "delete a network rule by serial number")
    @DeleteMapping("/{ruleSrl}")
    @Audited
    fun delete(@PathVariable ruleSrl: Long) =
        networkRuleService.delete(srl = ruleSrl)

}
