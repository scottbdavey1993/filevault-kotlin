package com.weaponofchoice.filevault.model

import java.time.Instant
import java.util.UUID

data class FileMetadata(
    val id: UUID,
    val originalFilename: String,
    val contentType: String?,
    val size: Long,
    val uploadedAt: Instant,
)
