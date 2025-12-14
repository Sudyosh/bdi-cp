package th.or.bdi.fund.service.file;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.service.file.port.UnifiedStorageServicePort;
import th.or.bdi.fund.service.file.port.UploadFileJobRepositoryPort;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileCleanupService {

    private final UploadFileJobRepositoryPort uploadFileJobRepositoryPort;
    private final UnifiedStorageServicePort unifiedStorageService;

    /**
     * ลบไฟล์ที่ไม่ได้ใช้และหมดอายุแล้ว
     */
    @Transactional
    public void cleanupUnusedExpiredFiles() {
        log.info("Starting file cleanup process...");

        try {
            // หาไฟล์ที่ควรถูกลบ
            List<FileUploadJobJpa> filesToDelete = uploadFileJobRepositoryPort.findUnusedExpiredFiles();

            if (filesToDelete.isEmpty()) {
                log.info("No files to delete");
                return;
            }

            log.info("Found {} files to delete", filesToDelete.size());

            // แยกข้อมูลไฟล์
            List<Long> fileIds = filesToDelete.stream()
                    .map(FileUploadJobJpa::getId)
                    .collect(Collectors.toList());

            List<String> objectNames = filesToDelete.stream()
                    .filter(file -> file.getObjectName() != null && !file.getObjectName().isEmpty())
                    .map(FileUploadJobJpa::getObjectName)
                    .collect(Collectors.toList());

            log.info("Files to delete - IDs: {}, ObjectNames: {}", fileIds, objectNames);

            // 1. ลบไฟล์จาก storage ก่อน
            int deletedFromStorage = 0;
            if (!objectNames.isEmpty()) {
                log.info("Deleting {} files from {} storage...", objectNames.size(),
                        unifiedStorageService.getStorageType());
                deletedFromStorage = unifiedStorageService.deleteFiles(objectNames);
                log.info("Deleted {} files from {} storage", deletedFromStorage,
                        unifiedStorageService.getStorageType());
            }

            // 2. ลบ records จาก database
            if (!fileIds.isEmpty()) {
                log.info("Deleting {} file records from database...", fileIds.size());
                uploadFileJobRepositoryPort.deleteByIds(fileIds);
                log.info("Deleted {} file records from database", fileIds.size());
            }

            log.info("File cleanup completed - Storage: {}/{}, Database: {}/{}",
                    deletedFromStorage, objectNames.size(),
                    fileIds.size(), fileIds.size());

        } catch (Exception e) {
            log.error("Error during file cleanup process", e);
            throw e;
        }
    }

    /**
     * ทำเครื่องหมายว่าไฟล์ถูกใช้แล้ว
     */
    @Transactional
    public void markFileAsUsed(Long fileId) {
        try {
            uploadFileJobRepositoryPort.markFileAsUsed(fileId);
            log.debug("Marked file {} as used", fileId);
        } catch (Exception e) {
            log.error("Error marking file {} as used", fileId, e);
            throw e;
        }
    }
}
