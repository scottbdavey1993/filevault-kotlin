
package com.weaponofchoice.filevault.controller

import com.weaponofchoice.filevault.model.FileMetadata
import com.weaponofchoice.filevault.service.FileStorageService
import org.springframework.core.io.Resource
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@RestController
@RequestMapping("/api/files")
class FileVaultController(
    private val fileStorageService: FileStorageService,
) {
    @PostMapping
    fun upload(
        @RequestParam("file") file: MultipartFile,
    ): ResponseEntity<FileMetadata> {
        val metadata = fileStorageService.upload(file)

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(metadata)
    }

    @GetMapping
    fun list(): ResponseEntity<List<FileMetadata>> = ResponseEntity.ok(fileStorageService.list())

    @GetMapping("/{id}")
    fun getMetadata(
        @PathVariable id: UUID,
    ): ResponseEntity<FileMetadata> = ResponseEntity.ok(fileStorageService.getMetadata(id))

    @GetMapping("/{id}/download")
    fun download(
        @PathVariable id: UUID,
    ): ResponseEntity<Resource> {
        val metadata = fileStorageService.getMetadata(id)
        val resource = fileStorageService.download(id)

        return ResponseEntity
            .ok()
            .contentType(
                metadata.contentType?.let {
                    org.springframework.http.MediaType
                        .parseMediaType(it)
                } ?: org.springframework.http.MediaType.APPLICATION_OCTET_STREAM,
            ).header(
                org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"${metadata.originalFilename}\"",
            ).body(resource)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID,
    ): ResponseEntity<Void> {
        fileStorageService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
