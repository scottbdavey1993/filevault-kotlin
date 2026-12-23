package com.weaponofchoice.mcp

import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import java.util.UUID

@Component
class FileVaultTools(
    restClientBuilder: RestClient.Builder,
    @Value("\${filevault.api.url:http://localhost:8080}") apiUrl: String
) {

    private val fileVaultClient: RestClient = restClientBuilder
        .baseUrl(apiUrl)
        .build()

    @McpTool(
        name = "ping",
        description = "Check that the FileVault MCP server is responding"
    )
    fun ping(): String {
        return "FileVault MCP server is alive!"
    }

    @McpTool(
        name = "list_files",
        description = "List all files stored in FileVault, including their metadata"
    )
    fun listFiles(): String {
        return fileVaultClient.get()
            .uri("/api/files")
            .retrieve()
            .body(String::class.java) ?: "[]"
    }

    @McpTool(
        name = "read_file",
        description = "Read the text contents of a file stored in FileVault using its file ID"
    )
    fun readFile(id: String): String {
        val fileId = UUID.fromString(id)

        return fileVaultClient.get()
            .uri("/api/files/{id}/download", fileId)
            .retrieve()
            .body(String::class.java)
            ?: "File is empty"
    }
}
