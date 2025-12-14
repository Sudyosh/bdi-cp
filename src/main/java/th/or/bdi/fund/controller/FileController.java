package th.or.bdi.fund.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.service.file.FileJobService;
import th.or.bdi.fund.service.file.port.UploadFileJobRepositoryPort;

@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "Files", description = "จัดการไฟล์")
@RequiredArgsConstructor
public class FileController {
    private final FileJobService uploadFileService;
    private final UploadFileJobRepositoryPort uploadFileJobRepo;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(
            @Parameter(description = "File to upload", content = @Content(mediaType = "multipart/form-data", schema = @Schema(type = "string", format = "binary"))) @RequestParam("file") MultipartFile file,
            @Parameter(description = "Module name เช่น user-profile, document, grant-application") @RequestParam("moduleName") String moduleName,
            @Parameter(description = "User ID (optional)") @RequestParam(value = "userId", required = false) String userId) {
        FileUploadJobJpa job = uploadFileService.createJobAndUploadFile(file, moduleName, userId);
        return ResponseEntity.ok(job);
    }

    @GetMapping("/upload-status")
    public ResponseEntity<?> getUploadStatus(@RequestParam("jobId") Long jobId) {
        FileUploadJobJpa job = uploadFileService.fileExists(jobId);
        return ResponseEntity.ok(job);
    }

    @GetMapping("/download")
    public ResponseEntity<?> downloadFile(@RequestParam("objectName") String objectName) {
        try {
            var result = uploadFileService.downloadFile(objectName);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + objectName)
                    .contentType(MediaType.parseMediaType(
                            result.getContentType() != null ? result.getContentType() : "application/octet-stream"))
                    .body(result.getResource());
        } catch (Exception e) {
            throw e;
        }
    }

    @GetMapping("/preview")
    public ResponseEntity<?> previewFile(@RequestParam("objectName") String objectName) {
        try {
            var result = uploadFileService.downloadFile(objectName);

            // ตรวจสอบว่าเป็นรูปภาพหรือไม่
            String contentType = result.getContentType();
            boolean isImage = contentType != null && contentType.startsWith("image/");

            if (isImage) {
                // แสดงรูปภาพในเบราว์เซอร์
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + objectName)
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(result.getResource());
            } else {
                // สำหรับไฟล์อื่นๆ ให้ดาวโหลด
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + objectName)
                        .contentType(MediaType
                                .parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                        .body(result.getResource());
            }
        } catch (Exception e) {
            throw e;
        }
    }

    @GetMapping("/exists")
    public ResponseEntity<?> exists(@RequestParam("fileId") Long fileId) {
        boolean ok = (fileId != null && fileId != 0L && uploadFileJobRepo.findById(fileId) != null);
        return ResponseEntity.ok(java.util.Map.of("exists", ok));
    }
}