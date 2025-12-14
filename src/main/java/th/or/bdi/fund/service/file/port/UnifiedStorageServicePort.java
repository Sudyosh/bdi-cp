package th.or.bdi.fund.service.file.port;

import java.util.List;

import th.or.bdi.fund.service.file.dto.DownloadedFileResult;

/**
 * Unified Storage Service สำหรับจัดการไฟล์ใน storage (MinIO, S3, etc.)
 * รวมทุก function ที่จำเป็นสำหรับ file management
 */
public interface UnifiedStorageServicePort {

    // File Upload Operations
    /**
     * อัปโหลดไฟล์ไปยัง storage
     * 
     * @param objectName  ชื่อไฟล์ใน storage
     * @param contentType content type ของไฟล์
     * @param fileBytes   ข้อมูลไฟล์
     * @throws Exception ถ้ามี error ในการอัปโหลด
     */
    void uploadFile(String originalFilename, String contentType, byte[] fileBytes) throws Exception;

    // File Download Operations
    /**
     * ดาวน์โหลดไฟล์จาก storage
     * 
     * @param objectName ชื่อไฟล์ใน storage
     * @return DownloadedFileResult ที่มี InputStream และ content type
     * @throws Exception ถ้ามี error ในการดาวน์โหลด
     */
    DownloadedFileResult downloadFile(String objectName) throws Exception;

    // File Delete Operations
    /**
     * ลบไฟล์เดียวจาก storage
     * 
     * @param objectName ชื่อไฟล์ใน storage
     * @return true ถ้าลบสำเร็จ, false ถ้าไฟล์ไม่มีอยู่
     * @throws Exception ถ้ามี error ในการลบไฟล์
     */
    boolean deleteFile(String objectName) throws Exception;

    /**
     * ลบไฟล์หลายไฟล์จาก storage
     * 
     * @param objectNames รายชื่อไฟล์ใน storage
     * @return จำนวนไฟล์ที่ลบสำเร็จ
     */
    int deleteFiles(List<String> objectNames);

    // File Check Operations
    /**
     * ตรวจสอบว่าไฟล์มีอยู่ใน storage หรือไม่
     * 
     * @param objectName ชื่อไฟล์ใน storage
     * @return true ถ้าไฟล์มีอยู่, false ถ้าไม่มี
     */
    boolean fileExists(String objectName);

    // Storage Information
    /**
     * รับชื่อ storage type ที่ใช้งานอยู่
     * 
     * @return ชื่อ storage type (minio, s3, etc.)
     */
    String getStorageType();

    /**
     * รับชื่อ bucket ที่ใช้งานอยู่
     * 
     * @return ชื่อ bucket
     */
    String getBucketName();
}
