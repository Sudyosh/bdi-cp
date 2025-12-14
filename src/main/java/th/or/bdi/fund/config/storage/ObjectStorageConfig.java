package th.or.bdi.fund.config.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;

import io.minio.MinioClient;
import lombok.extern.slf4j.Slf4j;

/**
 * Object Storage Configuration
 * ใช้ config เดียวกันทั้ง MinIO และ S3 - เปลี่ยนแค่ storage.type
 */
@Slf4j
@Configuration
public class ObjectStorageConfig {

    /*
     * หมายเหตุ: ใช้ OBJECT_STORAGE_* environment variables
     * - OBJECT_STORAGE_TYPE: minio | s3
     * - OBJECT_STORAGE_ENDPOINT: MinIO URL หรือ S3 endpoint
     * - OBJECT_STORAGE_REGION: S3 region (MinIO จะ ignore)
     * - OBJECT_STORAGE_ACCESS_KEY: Access Key ทั้งสองระบบ
     * - OBJECT_STORAGE_SECRET_KEY: Secret Key ทั้งสองระบบ
     * - OBJECT_STORAGE_BUCKET: Bucket name ทั้งสองระบบ
     */

    @Value("${storage.type}")
    private String storageType;

    @Value("${storage.endpoint}")
    private String endpoint;

    @Value("${storage.region}")
    private String region;

    @Value("${storage.access-key}")
    private String accessKey;

    @Value("${storage.secret-key}")
    private String secretKey;

    /**
     * Object Storage Client Bean (MinIO)
     * เปิดใช้งานเมื่อ storage.type=minio (default)
     */
    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "minio", matchIfMissing = true)
    public MinioClient objectStorageClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "s3")
    public AmazonS3 s3Client() {
        return AmazonS3ClientBuilder.standard()
                .withRegion(Regions.fromName(region))
                .withCredentials(new AWSStaticCredentialsProvider(
                        new BasicAWSCredentials(accessKey, secretKey)))
                .build();
    }

}
