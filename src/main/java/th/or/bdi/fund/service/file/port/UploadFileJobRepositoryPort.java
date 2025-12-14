package th.or.bdi.fund.service.file.port;

import java.util.List;

import th.or.bdi.fund.entity.FileUploadJobJpa;

public interface UploadFileJobRepositoryPort {
    FileUploadJobJpa save(FileUploadJobJpa job);

    FileUploadJobJpa findById(Long id);

    /**
     * หาไฟล์ที่ไม่ได้ใช้และหมดอายุแล้ว
     */
    List<FileUploadJobJpa> findUnusedExpiredFiles();

    /**
     * ลบไฟล์ตาม ID
     */
    void deleteById(Long id);

    /**
     * ลบไฟล์หลายไฟล์ตาม ID
     */
    void deleteByIds(List<Long> ids);

    /**
     * อัปเดตสถานะการใช้งานของไฟล์
     */
    void markFileAsUsed(Long fileId);
}