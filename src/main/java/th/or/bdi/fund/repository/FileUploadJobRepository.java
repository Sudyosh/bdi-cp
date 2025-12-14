package th.or.bdi.fund.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import th.or.bdi.fund.entity.FileUploadJobJpa;

public interface FileUploadJobRepository extends JpaRepository<FileUploadJobJpa, Long> {

    /**
     * หาไฟล์ที่ไม่ได้ใช้และหมดอายุแล้ว
     */
    @Query("SELECT f FROM FileUploadJobJpa f WHERE f.isUsed = false AND f.createdAt < :expiryDate")
    List<FileUploadJobJpa> findUnusedExpiredFiles(@Param("expiryDate") LocalDateTime expiryDate);

    /**
     * อัปเดตสถานะการใช้งานของไฟล์
     */
    @Modifying
    @Query("UPDATE FileUploadJobJpa f SET f.isUsed = true WHERE f.id = :fileId")
    void markFileAsUsed(@Param("fileId") Long fileId);
}
