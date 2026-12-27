package soia.authezat.domain.service.server

import soia.authezat.domain.service.server.values.Server
import java.util.UUID

interface ServerService {

    /**
     * Registers a new server and gives its creator access to it.
     *
     * A role named `{NAME}_SERVER` (the server name in uppercase) is created together with the server,
     * and is associated with both the server and the user identified by [createdBy].
     *
     * @param name the name of the server, also used to name its role
     * @param url the URL of the server, which must be HTTPS and must not point to an internal address
     * @param version the version of the server
     * @param createdBy the UUID of the user registering the server
     * @throws IllegalArgumentException if the URL is not allowed
     * @throws jakarta.persistence.EntityNotFoundException if the user cannot be found
     */
    fun save(name: String, url: String, version: Short, createdBy: UUID)

    /**
     * Changes the URL and version of the server identified by the given serial number.
     *
     * The user identified by [modifiedBy] must have a role associated with the server.
     * The name of the server cannot be changed.
     *
     * @param srl the serial number of the server to modify
     * @param url the new URL of the server, restricted in the same way as in [save]
     * @param version the new version of the server
     * @param modifiedBy the UUID of the user requesting the modification
     * @throws IllegalArgumentException if the URL is not allowed or the user has no access to the server
     * @throws jakarta.persistence.EntityNotFoundException if the server cannot be found
     */
    fun modify(srl: Long, url: String, version: Short, modifiedBy: UUID)

    /**
     * Finds every registered server, regardless of who has access to it.
     *
     * @return all servers, or an empty list if there are none
     */
    fun findAll(): List<Server>

    /**
     * Finds the servers that the given user can access through their roles.
     *
     * @param accessedBy the UUID of the user whose accessible servers are to be found
     * @return the accessible servers, or an empty list if there are none
     * @throws jakarta.persistence.EntityNotFoundException if the user cannot be found
     */
    fun findAll(accessedBy: UUID): List<Server>

}