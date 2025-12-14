package th.or.bdi.fund.service.signature;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.SignatureJpa;
import th.or.bdi.fund.entity.SignatureJpa.SignatureType;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.repository.SignatureRepository;
import th.or.bdi.fund.repository.UserRepository;
import th.or.bdi.fund.service.signature.dto.SignatureDto.SignatureRequest;
import th.or.bdi.fund.service.signature.dto.SignatureDto.SignatureResponse;
import th.or.bdi.fund.service.signature.dto.SignatureDto.SignatureUpdateRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class SignatureService {

    private final SignatureRepository signatureRepository;
    private final UserRepository userRepository;
    private final FileUploadJobRepository fileUploadJobRepository;

    @Transactional
    public SignatureResponse create(Long ownerId, SignatureRequest request) {
        // Validate owner exists
        BDIUserJpa owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new BaseNotFoundException("error.user.notfound", ownerId));

        // Validate file exists
        FileUploadJobJpa file = fileUploadJobRepository.findById(request.getFileId())
                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound", request.getFileId()));
        file.markAsUsed();

        // Create signature entity
        SignatureJpa signature = SignatureJpa.builder()
                .signatureType(request.getSignatureType())
                .owner(owner)
                .file(file)
                .build();

        signature = signatureRepository.save(signature);

        log.info("Created signature {} for owner {}", signature.getId(), ownerId);

        return mapToResponse(signature);
    }

    @Transactional(readOnly = true)
    public SignatureResponse getById(Long id, Long ownerId) {
        SignatureJpa signature = signatureRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new BaseNotFoundException("error.signature.notfound", id));

        return mapToResponse(signature);
    }

    @Transactional(readOnly = true)
    public List<SignatureResponse> getAllByOwner(Long ownerId) {
        List<SignatureJpa> signatures = signatureRepository.findByOwnerId(ownerId);
        return signatures.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SignatureResponse> getByType(Long ownerId, SignatureType signatureType) {
        List<SignatureJpa> signatures = signatureRepository.findByOwnerIdAndSignatureType(ownerId, signatureType);
        return signatures.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public SignatureResponse update(Long id, Long ownerId, SignatureUpdateRequest request) {
        SignatureJpa signature = signatureRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new BaseNotFoundException("error.signature.notfound", id));

        // Update file if provided
        if (request.getFileId() != null) {
            FileUploadJobJpa file = fileUploadJobRepository.findById(request.getFileId())
                    .orElseThrow(() -> new BaseNotFoundException("error.file.notfound", request.getFileId()));
            file.markAsUsed();
            signature.setFile(file);
        }

        signature = signatureRepository.save(signature);

        log.info("Updated signature {} for owner {}", id, ownerId);

        return mapToResponse(signature);
    }

    @Transactional
    public void delete(Long id, Long ownerId) {
        SignatureJpa signature = signatureRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new BaseNotFoundException("error.signature.notfound", id));

        signatureRepository.delete(signature);

        log.info("Deleted signature {} for owner {}", id, ownerId);
    }

    private SignatureResponse mapToResponse(SignatureJpa signature) {
        return SignatureResponse.builder()
                .id(signature.getId())
                .signatureType(signature.getSignatureType())
                .ownerId(signature.getOwner().getId())
                .ownerName(signature.getOwner().getDisplayName())
                .file(signature.getFile())
                .createdAt(signature.getCreatedAt())
                .updatedAt(signature.getUpdatedAt())
                .build();
    }
}
