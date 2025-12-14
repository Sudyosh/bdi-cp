package th.or.bdi.fund.service.file.adapter;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.service.file.port.UploadFileJobRepositoryPort;

@Repository
@RequiredArgsConstructor
public class FileUploadJobRepositoryAdapter implements UploadFileJobRepositoryPort {
    private final FileUploadJobRepository repository;

    public FileUploadJobJpa save(FileUploadJobJpa entity) {
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        return repository.save(entity);
    }

    public FileUploadJobJpa findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public List<FileUploadJobJpa> findUnusedExpiredFiles() {
        LocalDateTime expiryDate = LocalDateTime.now().minusDays(90); // Default 90 days
        return repository.findUnusedExpiredFiles(expiryDate);
    }

    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void deleteByIds(List<Long> ids) {
        repository.deleteAllById(ids);
    }

    @Transactional
    public void markFileAsUsed(Long fileId) {
        repository.markFileAsUsed(fileId);
    }
}
