package th.or.bdi.fund.service.file;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.service.FileSystemUtils;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.service.file.dto.DownloadedFileResult;
import th.or.bdi.fund.service.file.port.UnifiedStorageServicePort;
import th.or.bdi.fund.service.file.port.UploadFileJobRepositoryPort;

@Service
@RequiredArgsConstructor
public class FileJobServiceImpl implements FileJobService {
    private final UnifiedStorageServicePort unifiedStorageService;
    private final UploadFileJobRepositoryPort uploadFileJobRepositoryPort;

    private static final Logger log = LoggerFactory.getLogger(FileJobServiceImpl.class);
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "application/pdf");

    @Override
    public FileUploadJobJpa createJobAndUploadFile(MultipartFile file, String moduleName, String userId) {
        validateFile(file);
        FileSystemUtils.validateModuleName(moduleName);
        FileSystemUtils.validateUserId(userId);
        validateFileSize(file, userId);
        validateFileType(file, userId);

        String safeFilename = FileSystemUtils.sanitizeFilename(file.getOriginalFilename());
        byte[] fileBytes = readFileBytes(file, userId);
        FileUploadJobJpa job = createJobFromFile(safeFilename, moduleName, userId);
        job = uploadFileJobRepositoryPort.save(job);
        processAndLogUpload(job, safeFilename, file, fileBytes, moduleName, userId);
        return job;
    }

    @Override
    public FileUploadJobJpa getFileById(Long id) {
        return uploadFileJobRepositoryPort.findById(id);
    }

    @Override
    public FileUploadJobJpa fileExists(Long fileId) {
        if (fileId == null || fileId <= 0L) {
            throw new BaseNotFoundException("error.file.notfound", fileId);
        }
        FileUploadJobJpa file = uploadFileJobRepositoryPort.findById(fileId);
        if (file == null) {
            throw new BaseNotFoundException("error.file.notfound", fileId);
        }
        return file;
    }

    @Override
    public DownloadedFileResult downloadFile(String objectName) {
        try {
            return unifiedStorageService.downloadFile(objectName);
        } catch (Exception e) {
            log.error("Failed to download file: {}", objectName, e);
            throw new BaseBadRequestException("error.file.download_failed", String.valueOf(e.getMessage()));
        }
    }

    @Override
    public void markFileAsUsed(Long fileId) {
        if (fileId == null || fileId <= 0L) {
            throw new BaseBadRequestException("error.file.invalid", fileId);
        }

        FileUploadJobJpa file = uploadFileJobRepositoryPort.findById(fileId);
        if (file == null) {
            throw new BaseNotFoundException("error.file.notfound", fileId);
        }

        // อัปเดตสถานะการใช้งาน
        file.markAsUsed();
        uploadFileJobRepositoryPort.save(file);

        log.info("Marked file {} as used", fileId);
    }

    @Async
    @Override
    public void uploadFileAsync(Long jobId, String originalFilename, String contentType, byte[] fileBytes) {
        Optional.ofNullable(uploadFileJobRepositoryPort.findById(jobId)).ifPresent(job -> {
            try {
                job.markProcessing();
                uploadFileJobRepositoryPort.save(job);

                // ใช้ UnifiedStorageService สำหรับอัปโหลด
                unifiedStorageService.uploadFile(job.getObjectName(), contentType, fileBytes);

                job.markSuccess();
                log.info("Successfully uploaded file: {} to {} storage",
                        job.getObjectName(), unifiedStorageService.getStorageType());

            } catch (Exception e) {
                log.error("Failed to upload file to {} storage", unifiedStorageService.getStorageType(), e);
                job.markError(FileSystemUtils.getShortErrorMessage(e, 255));
            } finally {
                uploadFileJobRepositoryPort.save(job);
            }
        });
    }

    private void validateFile(MultipartFile file) {
        // validate request
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }
    }

    private void validateFileSize(MultipartFile file, String userId) {
        if (file.getSize() > MAX_FILE_SIZE) {
            log.warn("File size {} exceeds limit by user {}", file.getSize(), userId);
            throw new IllegalArgumentException("File size exceeds limit");
        }

    }

    private void validateFileType(MultipartFile file, String userId) {
        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            log.warn("File type {} not allowed by user {}", file.getContentType(), userId);
            throw new IllegalArgumentException("File type not allowed");
        }
    }

    private byte[] readFileBytes(MultipartFile file, String userId) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            log.error("Failed to read file for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to read file", e);
        }
    }

    private void processAndLogUpload(FileUploadJobJpa job, String safeFilename, MultipartFile file, byte[] fileBytes,
            String moduleName, String userId) {
        try {
            this.uploadFileAsync(job.getId(), safeFilename, file.getContentType(), fileBytes);
            log.info("User {} uploaded file {} to module {} as object {}", userId, safeFilename, moduleName,
                    job.getObjectName());
        } catch (Exception e) {
            log.error("Upload failed for user {} file {}: {}", userId, safeFilename, e.getMessage());
            throw e;
        }
    }

    private FileUploadJobJpa createJobFromFile(String safeFilename, String moduleName, String userId) {
        String objectName = FileSystemUtils.buildStorageObjectName(moduleName, userId, safeFilename);
        return new FileUploadJobJpa(objectName, safeFilename);
    }

}