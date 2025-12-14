package th.or.bdi.fund.service.external;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.AmazonS3Exception;
import com.amazonaws.services.s3.model.DeleteObjectsRequest;
import com.amazonaws.services.s3.model.DeleteObjectsResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.services.s3.model.ObjectMetadata;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.service.file.dto.DownloadedFileResult;
import th.or.bdi.fund.service.file.port.UnifiedStorageServicePort;

/**
 * AWS S3 Implementation ของ UnifiedStorageService
 * เปิดใช้งานเมื่อ storage.type=s3
 * 
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "s3")
public class S3UnifiedStorageServiceAdapter implements UnifiedStorageServicePort {

    private final AmazonS3 s3Client;

    @Value("${storage.bucket}")
    private String bucket;

    @Value("${storage.region}")
    private String region;

    @Value("${storage.access-key}")
    private String accessKey;

    @Value("${storage.secret-key}")
    private String secretKey;

    @Override
    public void uploadFile(String objectName, String contentType, byte[] fileBytes) throws Exception {

        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(fileBytes.length);

            s3Client.putObject(bucket, objectName, new ByteArrayInputStream(fileBytes),
                    metadata);
            log.info("Successfully uploaded file: {} to S3 bucket: {}", objectName,
                    bucket);
        } catch (Exception e) {
            log.error("Failed to upload file: {} to S3", objectName, e);
            throw new BaseInternalServerErrorException("Failed to upload file to S3: " +
                    e.getMessage());
        }
    }

    @Override
    public DownloadedFileResult downloadFile(String objectName) throws Exception {

        try {
            S3Object s3Object = s3Client.getObject(bucket, objectName);
            S3ObjectInputStream inputStream = s3Object.getObjectContent();
            ObjectMetadata metadata = s3Object.getObjectMetadata();

            InputStreamResource resource = new InputStreamResource(inputStream);
            return new DownloadedFileResult(resource, metadata.getContentType());
        } catch (AmazonS3Exception e) {
            if (e.getStatusCode() == 404) {
                throw new BaseNotFoundException("error.file.name.notfound" + objectName);
            }
            throw new BaseInternalServerErrorException("S3 error: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteFile(String objectName) throws Exception {

        try {
            s3Client.deleteObject(bucket, objectName);
            log.info("Successfully deleted file: {} from S3 bucket: {}", objectName,
                    bucket);
            return true;
        } catch (AmazonS3Exception e) {
            if (e.getStatusCode() == 404) {
                log.warn("File not found in S3: {}", objectName);
                return false;
            }
            log.error("S3 error while deleting file: {}", objectName, e);
            throw e;
        }
    }

    @Override
    public int deleteFiles(List<String> objectNames) {
        if (objectNames == null || objectNames.isEmpty()) {
            log.debug("No files to delete");
            return 0;
        }

        try {
            DeleteObjectsRequest deleteRequest = new DeleteObjectsRequest(bucket);
            List<DeleteObjectsRequest.KeyVersion> keys = objectNames.stream()
                    .map(DeleteObjectsRequest.KeyVersion::new)
                    .collect(Collectors.toList());
            deleteRequest.setKeys(keys);

            DeleteObjectsResult result = s3Client.deleteObjects(deleteRequest);
            return result.getDeletedObjects().size();
        } catch (Exception e) {
            log.error("Error during S3 bulk delete", e);
            return 0;
        }
    }

    @Override
    public boolean fileExists(String objectName) {

        try {
            s3Client.getObjectMetadata(bucket, objectName);
            return true;
        } catch (AmazonS3Exception e) {
            if (e.getStatusCode() == 404) {
                return false;
            }
            log.error("S3 error while checking file existence: {}", objectName, e);
            return false;
        }
    }

    @Override
    public String getStorageType() {
        return "s3";
    }

    @Override
    public String getBucketName() {
        return bucket;
    }
}
