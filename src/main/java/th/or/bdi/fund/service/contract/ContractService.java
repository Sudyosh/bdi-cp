package th.or.bdi.fund.service.contract;

import java.util.Arrays;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus.SubmitDocumentStatus;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.repository.ApprovalLetterRepository;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.SignatureRepository;
import th.or.bdi.fund.service.grantapplication.ApplicationManagementService;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;
import th.or.bdi.fund.service.grantapplication.mapper.GrantApplicationMapper;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final GrantApplicationRepository grantApplicationRepo;
    private final ApplicationManagementService applicationManagementService;
    private final ApprovalLetterRepository approvalLetterRepository;
    private final FileUploadJobRepository fileUploadJobRepository;
    private final SignatureRepository signatureRepository;

    public Page<GrantApplicationResponse> getListOfContractingProcess(Long userId, Pageable pageable) {
        List<SubmitDocumentStatus> contratingProcessStatus = Arrays.asList(
                SubmitDocumentStatus.CONTRACT_WAIR_FOR_SIGNOFF,
                SubmitDocumentStatus.CONTRACT_PENDING_REVIEW,
                SubmitDocumentStatus.CONTRACT_RETURNED_FOR_REVISION,
                SubmitDocumentStatus.CONTRACT_PASSED_REVIEW,
                SubmitDocumentStatus.CONTRACT_COMPLETED,
                SubmitDocumentStatus.CONTRACT_WITHDRAWN,
                SubmitDocumentStatus.CONTRACT_CONFIRM_WITHDRAWAL);

        Page<GrantApplicationJpa> grants = grantApplicationRepo
                .findByUserIdAndSubmitDocumentStatusIn(userId, contratingProcessStatus, pageable);
        return grants.map(g -> {
            Language projectGrantName = applicationManagementService.getProjectGrantName(g);
            return GrantApplicationMapper.mapToResponseWithMaskSubmitDocumentStatus(g, projectGrantName);
        });
    }

}
