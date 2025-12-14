package th.or.bdi.fund.entity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.FileStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "system_file_upload_job")
public class FileUploadJobJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String objectName;
    private String originalFilename;
    private String status; // เช่น PENDING, PROCESSING, SUCCESS, ERROR
    private String message;
    private Long durationMillis;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;

    // New fields for file management
    @Column(name = "is_used", nullable = false)
    @Builder.Default
    private Boolean isUsed = false; // เช็คว่าไฟล์นี้ถูกใช้ไปแล้วหรือไม่

    @Column(name = "retention_days", nullable = false)
    @Builder.Default
    private Integer retentionDays = 2; // จำนวนวันที่เก็บไฟล์ (default 90 วัน)

    @Column(name = "bucket_name")
    private String bucketName; // ชื่อ bucket ที่เก็บไฟล์

    private FileUploadJobJpa(Long id) {
        this.id = id;
    }

    public static FileUploadJobJpa referenceOf(Long id) {
        return new FileUploadJobJpa(id);
    }

    /**
     * สร้าง job ใหม่ (pending)
     */
    public FileUploadJobJpa(String objectName, String originalFilename) {
        this.objectName = objectName;
        this.originalFilename = originalFilename;
        this.status = FileStatus.PENDING.name();
        this.createdAt = LocalDateTime.now();
        this.isUsed = false;
        this.retentionDays = 2;
        this.bucketName = null;
    }

    /**
     * เปลี่ยนสถานะเป็น processing
     */
    public void markProcessing() {
        this.status = FileStatus.PROCESSING.name();
    }

    /**
     * เปลี่ยนสถานะเป็น success และคำนวณ duration
     */
    public void markSuccess() {
        this.status = FileStatus.SUCCESS.name();
        this.finishedAt = LocalDateTime.now();
        this.durationMillis = Duration.between(this.createdAt, this.finishedAt).toMillis();
    }

    /**
     * เปลี่ยนสถานะเป็น error พร้อมบันทึก message และคำนวณ duration
     */
    public void markError(String message) {
        this.status = FileStatus.ERROR.name();
        this.message = message;
        this.finishedAt = LocalDateTime.now();
        this.durationMillis = Duration.between(this.createdAt, this.finishedAt).toMillis();
    }

    /**
     * เปลี่ยนสถานะเป็น error พร้อมบันทึก exception message
     */
    public void markError(Throwable t) {
        markError(t != null ? t.getMessage() : null);
    }

    /**
     * ตรวจสอบว่างานเสร็จสมบูรณ์หรือ error แล้วหรือไม่
     */
    public boolean isDownloadAble() {
        return Objects.equals(status, FileStatus.SUCCESS.name());
    }

    /**
     * ตรวจสอบว่าไฟล์ถูกใช้แล้วหรือไม่
     */
    @JsonIgnore
    public boolean isFileUsed() {
        return Boolean.TRUE.equals(isUsed);
    }

    /**
     * ตรวจสอบว่าไฟล์หมดอายุแล้วหรือไม่
     * เงื่อนไข: ไฟล์ต้องยังไม่ถูกนำมาใช้ (isUsed = false)
     */
    public boolean isExpired() {
        // ไฟล์ที่ถูกใช้แล้วไม่ถือว่าหมดอายุ
        if (isFileUsed()) {
            return false;
        }

        if (createdAt == null || retentionDays == null) {
            return false;
        }
        LocalDateTime expiryDate = createdAt.plusDays(retentionDays);
        return LocalDateTime.now().isAfter(expiryDate);
    }

    /**
     * ตรวจสอบว่าไฟล์ควรถูกลบหรือไม่ (ไม่ได้ใช้และหมดอายุ)
     */
    public boolean shouldBeDeleted() {
        return isExpired(); // isExpired() จะเช็ค isUsed อยู่แล้ว
    }

    /**
     * ทำเครื่องหมายว่าไฟล์ถูกใช้แล้ว
     */
    public void markAsUsed() {
        this.isUsed = true;
    }

    /**
     * ตั้งค่าวันที่หมดอายุ
     */
    public void setRetentionDays(Integer retentionDays) {
        if (retentionDays != null && retentionDays > 0) {
            this.retentionDays = retentionDays;
        }
    }

}
