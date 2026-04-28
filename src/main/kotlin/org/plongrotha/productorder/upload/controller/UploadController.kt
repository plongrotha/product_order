package org.plongrotha.productorder.upload.controller

import io.swagger.v3.oas.annotations.Operation
import org.plongrotha.productorder.upload.service.MinioService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api")
class UploadController(
    private val minioService: MinioService
) {

    @PostMapping(value = ["/upload"], consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @Operation(summary = "Upload images")
    fun uploadFile(@RequestParam("file") file: MultipartFile): ResponseEntity<*> {

        if (file.isEmpty) {
            return ResponseEntity.badRequest().body("Please select a file to upload.")
        }

        return try {
            val fileUrl = minioService.uploadImage(file)
            ResponseEntity.ok(mapOf("message" to "Upload successful", "url" to fileUrl))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Could not upload the file: ${e.message}")
        }
    }

    @GetMapping("/images")
    @Operation(summary = "Get all uploaded images")
    fun getAllImages(): ResponseEntity<List<String>> {
        return try {
            val images = minioService.getAllImage()
            ResponseEntity.ok(images)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(emptyList())
        }
    }
}