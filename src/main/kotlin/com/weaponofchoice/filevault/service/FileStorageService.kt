
package com.weaponofchoice.filevault.service

import com.weaponofchoice.filevault.model.FileMetadata
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID

@Service
class FileStorageService(
    @Value("\${filevault.storage.location}")
    storageLocation: String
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

        Files.copy(file.inputStream, destination)

        val fileMetadata = FileMetadata(
            id = id,
            originalFilename = file.originalFilename ?: "unknown",
            contentType = file.contentType,
            size = file.size,
            uploadedAt = Instant.now()
        )

        metadata[id] = fileMetadata

        return fileMetadata
    }

    fun list(): List<FileMetadata> {
        return metadata.values.toList()
    }
}
