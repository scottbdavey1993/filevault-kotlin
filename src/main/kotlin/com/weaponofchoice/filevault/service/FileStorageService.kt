
package com.weaponofchoice.filevault.service

import com.weaponofchoice.filevault.model.FileMetadata
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID

@Service
class FileStorageService(
    @Value("\${filevault.storage.location}")
    storageLocation: String,
) {
    private val storagePath: Path = Path.of(storageLocation)
    private val metadata = mutableMapOf<UUID, FileMetadata>()

    init {
        Files.createDirectories(storagePath)
    }

    fun upload(file: MultipartFile): FileMetadata {
        require(!file.isEmpty) { "File cannot be empty" }

        val id = UUID.randomUUID()
        val destination = storagePath.resolve(id.toString())

        file.inputStream.use { input ->
            Files.copy(input, destination)
        }

        val fileMetadata =
            FileMetadata(
                id = id,
                originalFilename = file.originalFilename ?: "unknown",
                contentType = file.contentType,
                size = file.size,
                uploadedAt = Instant.now(),
            )

        metadata[id] = fileMetadata

        return fileMetadata
    }

    fun list(): List<FileMetadata> = metadata.values.toList()

    fun getMetadata(id: UUID): FileMetadata =
        metadata[id]
            ?: throw NoSuchElementException("File not found: $id")

    fun download(id: UUID): Resource {
        getMetadata(id)

        val filePath = storagePath.resolve(id.toString())
        val resource = UrlResource(filePath.toUri())

        if (!resource.exists() || !resource.isReadable) {
            throw NoSuchElementException("File not found: $id")
        }

        return resource
    }

    fun delete(id: UUID) {
        getMetadata(id)

        val filePath = storagePath.resolve(id.toString())
        Files.delete(filePath)

        metadata.remove(id)
    }
}
