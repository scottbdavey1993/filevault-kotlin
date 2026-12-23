package com.weaponofchoice.mcp

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult
import io.modelcontextprotocol.spec.McpSchema.PromptMessage
import io.modelcontextprotocol.spec.McpSchema.Role
import io.modelcontextprotocol.spec.McpSchema.TextContent
import org.springframework.ai.mcp.annotation.McpPrompt
import org.springframework.stereotype.Component

@Component
class FileVaultPrompts {

    @McpPrompt(
        name = "summarise_files",
        description = "Generate a summary of the files stored in FileVault"
    )
    fun summariseFiles(): GetPromptResult {

        val message = """
            Please summarise the files currently stored in FileVault.

            1. Use the list_files tool to retrieve the available files.
            2. Summarise how many files are stored.
            3. List each filename, content type and file size.
            4. Highlight any interesting patterns in the stored files.

            Present the results in a clear, readable format.
        """.trimIndent()

        return GetPromptResult.builder(
            listOf(
                PromptMessage(
                    Role.USER,
                    TextContent.builder(message).build()
                )
            )
        )
            .description("Summarise the files stored in FileVault")
            .build()
    }
}
