
package com.weaponofchoice.filevault.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.mock.web.MockMultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

class FileStorageServiceTest {
    @TempDir
    lateinit var tempDir: Path

    private fun createService(): FileStorageService = FileStorageService(tempDir.toString())

    @Test
    fun `should upload file and return metadata`() {
        val service = createService()

        val file =
            MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello FileVault".toByteArray(),
            )

        val result = service.upload(file)

        assertEquals("test.txt", result.originalFilename)
        assertEquals("text/plain", result.contentType)
        assertEquals(15, result.size)
        assertTrue(Files.exists(tempDir.resolve(result.id.toString())))
    }

    @Test
    fun `should list uploaded files`() {
        val service = createService()

        val file =
            MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello".toByteArray(),
            )

        service.upload(file)

        val result = service.list()

        assertEquals(1, result.size)
        assertEquals("test.txt", result[0].originalFilename)
    }

    @Test
    fun `should throw exception when uploading empty file`() {
        val service = createService()

        val file =
            MockMultipartFile(
                "file",
                "empty.txt",
                "text/plain",
                ByteArray(0),
            )

        assertThrows(IllegalArgumentException::class.java) {
            service.upload(file)
        }
    }

    @Test
    fun `should throw exception when file does not exist`() {
        val service = createService()

        assertThrows(NoSuchElementException::class.java) {
            service.getMetadata(UUID.randomUUID())
        }
    }

    @Test
    fun `should delete uploaded file`() {
        val service = createService()

        val file =
            MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello".toByteArray(),
            )

        val metadata = service.upload(file)

        service.delete(metadata.id)

        assertFalse(Files.exists(tempDir.resolve(metadata.id.toString())))
        assertTrue(service.list().isEmpty())
    }
}
