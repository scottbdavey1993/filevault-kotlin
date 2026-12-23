package com.weaponofchoice.mcp.service

import org.springframework.ai.mcp.annotation.McpResource
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class FileVaultResources(
    restClientBuilder: RestClient.Builder,
    @Value("\${filevault.api.url:http://localhost:8080}") apiUrl: String
) {

    private val fileVaultClient: RestClient = restClientBuilder
        .baseUrl(apiUrl)
        .build()

    @McpResource(
        uri = "filevault://files",
        name = "FileVault files",
        description = "A list of all files stored in FileVault, including their metadata",
        mimeType = "application/json"
    )
    fun getFiles(): String {
        return fileVaultClient.get()
            .uri("/api/files")
            .retrieve()
            .body(String::class.java) ?: "[]"
    }
}
