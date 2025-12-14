package th.or.bdi.fund.service.approvalletter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.entity.ApprovalLetterJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.SignatureJpa;
import th.or.bdi.fund.entity.SignatureLog;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.ApprovalLetterRepository;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.repository.SignatureRepository;
import th.or.bdi.fund.service.approvalletter.dto.SignOffApprovalLetterDto.SignOffApprovalLetterRequest;
import th.or.bdi.fund.service.approvalletter.dto.SignOffApprovalLetterDto.SignOffApprovalLetterResponse;
import th.or.bdi.fund.service.approvalletter.dto.SignOffApprovalLetterDto.SignOffApprovalLetterUpdateRequest;
import th.or.bdi.fund.service.approvalletter.dto.SignOffApprovalLetterDto.SignatureResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class SignOffApprovalLetterService {

    private final ApprovalLetterRepository approvalLetterRepository;
    private final FileUploadJobRepository fileUploadJobRepository;
    private final SignatureRepository signatureRepository;

    @Transactional
    public SignOffApprovalLetterResponse create(SignOffApprovalLetterRequest request) {
        // Validate file exists
        FileUploadJobJpa file = fileUploadJobRepository.findById(request.getFileId())
                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound", request.getFileId()));
        file.markAsUsed();
        fileUploadJobRepository.save(file);

        // Create notification letter with signature
        ApprovalLetterJpa.ApprovalLetterJpaBuilder letterBuilder = ApprovalLetterJpa.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .file(file);

        // Add signature
        if (request.getSignature() != null) {
            SignatureJpa signature = signatureRepository.findById(request.getSignature().getSignatureId())
                    .orElseThrow(() -> new BaseNotFoundException("error.signature.notfound",
                            request.getSignature().getSignatureId()));

            SignatureLog letterSignature = SignatureLog.builder()
                    .signature(signature)
                    .signedDate(request.getSignature().getSignedDate())
                    .build();

            letterBuilder.signature(letterSignature);
        }

        ApprovalLetterJpa letter = approvalLetterRepository.save(letterBuilder.build());

        log.info("Created approval letter {} with signature", letter.getId());

        return mapToResponse(letter);
    }

    @Transactional(readOnly = true)
    public SignOffApprovalLetterResponse getById(Long id) {
        ApprovalLetterJpa letter = approvalLetterRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException("error.approval_letter.notfound", id));

        return mapToResponse(letter);
    }

    @Transactional(readOnly = true)
    public List<SignOffApprovalLetterResponse> getAll() {
        List<ApprovalLetterJpa> letters = approvalLetterRepository.findAllByOrderByCreatedAtDesc();
        return letters.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public SignOffApprovalLetterResponse update(Long id, SignOffApprovalLetterUpdateRequest request) {
        ApprovalLetterJpa letter = approvalLetterRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException("error.approval_letter.notfound", id));

        // Update basic fields
        if (request.getTitle() != null) {
            letter.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            letter.setDescription(request.getDescription());
        }

        // Update file if provided
        if (request.getFileId() != null) {
            FileUploadJobJpa file = fileUploadJobRepository.findById(request.getFileId())
                    .orElseThrow(() -> new BaseNotFoundException("error.file.notfound", request.getFileId()));
            file.markAsUsed();
            fileUploadJobRepository.save(file);
            letter.setFile(file);
        }

        // Update signature if provided
        if (request.getSignature() != null) {
            SignatureJpa signature = signatureRepository.findById(request.getSignature().getSignatureId())
                    .orElseThrow(() -> new BaseNotFoundException("error.signature.notfound",
                            request.getSignature().getSignatureId()));

            SignatureLog letterSignature = SignatureLog.builder()
                    .signature(signature)
                    .signedDate(request.getSignature().getSignedDate())
                    .build();

            letter.setSignature(letterSignature);
        }

        letter = approvalLetterRepository.save(letter);

        log.info("Updated approval letter {}", id);

        return mapToResponse(letter);
    }

    @Transactional
    public void delete(Long id) {
        ApprovalLetterJpa letter = approvalLetterRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException("error.approval_letter.notfound", id));

        approvalLetterRepository.delete(letter);

        log.info("Deleted approval letter {}", id);
    }

    private SignOffApprovalLetterResponse mapToResponse(ApprovalLetterJpa letter) {
        SignatureResponse signatureResponse = null;
        if (letter.getSignature() != null) {
            signatureResponse = SignatureResponse.builder()
                    .signature(letter.getSignature().getSignature())
                    .signedDate(letter.getSignature().getSignedDate())
                    .build();
        }

        return SignOffApprovalLetterResponse.builder()
                .id(letter.getId())
                .title(letter.getTitle())
                .description(letter.getDescription())
                .file(letter.getFile())
                .signature(signatureResponse)
                .createdAt(letter.getCreatedAt())
                .updatedAt(letter.getUpdatedAt())
                .build();
    }
}
