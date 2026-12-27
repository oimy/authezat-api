package soia.authezat.app.controller.network

import io.swagger.v3.oas.annotations.Operation
import org.springframework.web.bind.annotation.*
import soia.authezat.app.controller.network.payloads.NetworkPodPayload
import soia.authezat.app.controller.network.payloads.NetworkPodSavePayload
import soia.authezat.domain.service.network.NetworkPodService
import soia.authezat.infra.database.auditor.annotations.Audited

@RestController
@RequestMapping("/network/pods")
class NetworkPodController(
    private val networkPodService: NetworkPodService,
) {

    @Operation(summary = "create a network pod", description = "register a new network pod")
    @PostMapping
    @Audited
    fun save(@RequestBody podSave: NetworkPodSavePayload) =
        networkPodService.save(
            name = podSave.name,
            namespace = podSave.namespace,
            labelMap = podSave.labelMap,
            ports = podSave.ports
        )

    @Operation(summary = "find all network pods", description = "find all network pods registered in the system")
    @GetMapping
    fun findAll(): List<NetworkPodPayload> =
        networkPodService.findAll().map { NetworkPodPayload(it) }

}
