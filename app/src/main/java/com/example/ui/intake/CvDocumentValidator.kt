package com.example.ui.intake

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.example.domain.model.CvAttachmentMetadata

sealed class CvValidationResult {
    data object Cancelled : CvValidationResult()
    data class Valid(val metadata: CvAttachmentMetadata) : CvValidationResult()
    data class Invalid(val message: String) : CvValidationResult()
}

object CvDocumentValidator {

    const val MAX_CV_SIZE_BYTES: Long = 15L * 1024L * 1024L // 15 MB

    val ALLOWED_CV_MIME_TYPES: Set<String> = setOf(
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    )

    val OPEN_DOCUMENT_MIME_ARRAY: Array<String> = ALLOWED_CV_MIME_TYPES.toTypedArray()

    fun validateAndInspect(
        uri: Uri?,
        contentResolver: ContentResolver
    ): CvValidationResult {
        if (uri == null) {
            return CvValidationResult.Cancelled
        }

        val mimeType = contentResolver.getType(uri)?.lowercase()?.trim()
        if (mimeType == null || mimeType !in ALLOWED_CV_MIME_TYPES) {
            return CvValidationResult.Invalid(
                "Unsupported file type (${mimeType ?: "unknown"}). Attach a PDF or DOCX CV."
            )
        }

        var fileName = uri.lastPathSegment ?: "cv_document"
        var sizeBytes = 0L

        runCatching {
            contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let {
                            fileName = it
                        }
                    }
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        }

        if (sizeBytes <= 0L) {
            runCatching {
                contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    if (afd.length > 0L) {
                        sizeBytes = afd.length
                    }
                }
            }
        }

        if (sizeBytes > MAX_CV_SIZE_BYTES) {
            return CvValidationResult.Invalid(
                "Selected CV exceeds the 15 MB limit. Please choose a smaller PDF or DOCX."
            )
        }

        runCatching {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        return CvValidationResult.Valid(
            CvAttachmentMetadata(
                uriString = uri.toString(),
                fileName = fileName,
                mimeType = mimeType,
                sizeBytes = sizeBytes.coerceAtLeast(0L)
            )
        )
    }

    fun validateMetadataDirect(
        uri: Uri?,
        mimeType: String?,
        fileName: String,
        sizeBytes: Long
    ): CvValidationResult {
        if (uri == null) return CvValidationResult.Cancelled
        val normalizedMime = mimeType?.lowercase()?.trim()
        if (normalizedMime == null || normalizedMime !in ALLOWED_CV_MIME_TYPES) {
            return CvValidationResult.Invalid(
                "Unsupported file type (${normalizedMime ?: "unknown"}). Attach a PDF or DOCX CV."
            )
        }
        if (sizeBytes > MAX_CV_SIZE_BYTES) {
            return CvValidationResult.Invalid(
                "Selected CV exceeds the 15 MB limit. Please choose a smaller PDF or DOCX."
            )
        }
        return CvValidationResult.Valid(
            CvAttachmentMetadata(
                uriString = uri.toString(),
                fileName = fileName.ifBlank { "cv_document" },
                mimeType = normalizedMime,
                sizeBytes = sizeBytes.coerceAtLeast(0L)
            )
        )
    }
}
