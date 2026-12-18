package com.weaponofchoice.filevault.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(
    properties = ["filevault.storage.location=build/test-uploads"],
)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FileVaultControllerTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `should upload file and return created response`() {
        val file =
            MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello FileVault".toByteArray(),
            )

        mockMvc
            .perform(multipart("/api/files").file(file))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.originalFilename").value("test.txt"))
            .andExpect(jsonPath("$.contentType").value("text/plain"))
    }

    @Test
    fun `should list uploaded files`() {
        val file =
            MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello FileVault".toByteArray(),
            )

        mockMvc.perform(multipart("/api/files").file(file))

        mockMvc
            .perform(get("/api/files"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].originalFilename").value("test.txt"))
    }

    @Test
    fun `should return not found for unknown file`() {
        mockMvc
            .perform(get("/api/files/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should delete uploaded file`() {
        val file =
            MockMultipartFile(
                "file",
                "delete-me.txt",
                "text/plain",
                "Delete me".toByteArray(),
            )

        val uploadResponse =
            mockMvc
                .perform(multipart("/api/files").file(file))
                .andExpect(status().isCreated)
                .andReturn()

        val responseBody = uploadResponse.response.contentAsString
        val id =
            Regex(""""id":"([^"]+)"""")
                .find(responseBody)
                ?.groupValues
                ?.get(1)
                ?: error("No file ID returned")

        mockMvc
            .perform(delete("/api/files/$id"))
            .andExpect(status().isNoContent)

        mockMvc
            .perform(get("/api/files/$id"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should download uploaded file`() {
        val content = "Hello FileVault"

        val file =
            MockMultipartFile(
                "file",
                "download.txt",
                "text/plain",
                content.toByteArray(),
            )

        val uploadResponse =
            mockMvc
                .perform(
                    multipart("/api/files").file(file),
                ).andExpect(status().isCreated)
                .andReturn()

        val id =
            Regex(""""id":"([^"]+)"""")
                .find(uploadResponse.response.contentAsString)
                ?.groupValues
                ?.get(1)
                ?: error("No file ID returned")

        mockMvc
            .perform(get("/api/files/$id/download"))
            .andExpect(status().isOk)
            .andExpect(content().string(content))
            .andExpect(
                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                    .header()
                    .string(
                        "Content-Disposition",
                        "attachment; filename=\"download.txt\"",
                    ),
            )
    }
}
