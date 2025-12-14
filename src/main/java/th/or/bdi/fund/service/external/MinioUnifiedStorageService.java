package th.or.bdi.fund.service.external;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.ErrorResponseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.service.file.dto.DownloadedFileResult;
import th.or.bdi.fund.service.file.port.UnifiedStorageServicePort;

/**
 * MinIO Implementation ของ UnifiedStorageService
 * เปิดใช้งานเมื่อ storage.type=minio (default)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "minio", matchIfMissing = true)
public class MinioUnifiedStorageService implements UnifiedStorageServicePort {

    private final MinioClient objectStorageClient;

    @Value("${storage.bucket}")
    private String bucket;

    public void uploadFile(String objectName, String contentType, byte[] fileBytes) throws Exception {
        try {
            log.debug("Uploading file: {} to bucket: {}", objectName, bucket);

            try (ByteArrayInputStream is = new ByteArrayInputStream(fileBytes)) {
                objectStorageClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucket)
                                .object(objectName)
                                .stream(is, fileBytes.length, -1)
                                .contentType(contentType)
                                .build());
            }

            log.info("Successfully uploaded file: {} to bucket: {}", objectName, bucket);

        } catch (Exception e) {
            log.error("Failed to upload file: {} to MinIO", objectName, e);
            throw new BaseInternalServerErrorException("Failed to upload file to storage: " + e.getMessage());
        }
    }

    public DownloadedFileResult downloadFile(String objectName) throws Exception {
        try {
            log.debug("Downloading file: {} from bucket: {}", objectName, bucket);

            StatObjectResponse stat = objectStorageClient.statObject(
                    StatObjectArgs.builder().bucket(bucket).object(objectName).build());
            String contentType = stat.contentType();

            InputStreamResource resource = new InputStreamResource(objectStorageClient.getObject(
                    GetObjectArgs.builder().bucket(bucket).object(objectName).build()));

            log.info("Successfully downloaded file: {} from bucket: {}", objectName, bucket);
            return new DownloadedFileResult(resource, contentType);

        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                throw new BaseNotFoundException("error.file.name.notfound", objectName);
            }
            log.error("MinIO error while downloading file: {}", objectName, e);
            throw new BaseInternalServerErrorException("Storage error: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while downloading file: {}", objectName, e);
            throw new BaseInternalServerErrorException("Failed to download file: " + e.getMessage());
        }
    }

    public boolean deleteFile(String objectName) throws Exception {
        try {
            log.debug("Attempting to delete file: {} from bucket: {}", objectName, bucket);

            // ตรวจสอบว่าไฟล์มีอยู่หรือไม่ก่อน
            if (!fileExists(objectName)) {
                log.warn("File not found in storage: {}", objectName);
                return false;
            }

            // ลบไฟล์
            objectStorageClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build());

            log.info("Successfully deleted file: {} from bucket: {}", objectName, bucket);
            return true;

        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                log.warn("File not found in storage: {}", objectName);
                return false;
            }
            log.error("MinIO error while deleting file: {}", objectName, e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while deleting file: {}", objectName, e);
            throw e;
        }
    }

    public int deleteFiles(List<String> objectNames) {
        if (objectNames == null || objectNames.isEmpty()) {
            log.debug("No files to delete");
            return 0;
        }

        log.info("Starting bulk delete of {} files", objectNames.size());
        int successCount = 0;
        int failureCount = 0;
        List<String> failedFiles = new ArrayList<>();

        for (String objectName : objectNames) {
            try {
                if (deleteFile(objectName)) {
                    successCount++;
                } else {
                    failureCount++;
                    failedFiles.add(objectName);
                }
            } catch (Exception e) {
                failureCount++;
                failedFiles.add(objectName);
                log.error("Failed to delete file: {}", objectName, e);
            }
        }

        log.info("Bulk delete completed. Success: {}, Failed: {}", successCount, failureCount);
        if (!failedFiles.isEmpty()) {
            log.warn("Failed to delete files: {}", failedFiles);
        }

        return successCount;
    }

    public boolean fileExists(String objectName) {
        try {
            objectStorageClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build());
            return true;
        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                return false;
            }
            log.error("MinIO error while checking file existence: {}", objectName, e);
            return false;
        } catch (Exception e) {
            log.error("Unexpected error while checking file existence: {}", objectName, e);
            return false;
        }
    }

    public String getStorageType() {
        return "minio";
    }

    public String getBucketName() {
        return bucket;
    }
}
