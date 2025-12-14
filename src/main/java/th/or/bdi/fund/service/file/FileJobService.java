package th.or.bdi.fund.service.file;

import org.springframework.web.multipart.MultipartFile;

import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.service.file.dto.DownloadedFileResult;

public interface FileJobService {
    FileUploadJobJpa createJobAndUploadFile(MultipartFile file, String moduleName, String userId);

    FileUploadJobJpa getFileById(Long fileId);

    FileUploadJobJpa fileExists(Long fileId);

    DownloadedFileResult downloadFile(String objectName);

    void uploadFileAsync(Long jobId, String originalFilename, String contentType, byte[] fileBytes);

    /**
     * ทำเครื่องหมายว่าไฟล์ถูกใช้แล้ว
     */
    void markFileAsUsed(Long fileId);
}