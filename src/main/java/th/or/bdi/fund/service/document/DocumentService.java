package th.or.bdi.fund.service.document;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JasperPrint;
import th.or.bdi.fund.domain.valueobject.EntityType;
import th.or.bdi.fund.domain.valueobject.OrganizationCodeEnum;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.VotingAgendaItemJpa;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.VotingAgendaItemRepository;
import th.or.bdi.fund.service.document.dto.ApprovalDocumentParam;
import th.or.bdi.fund.util.DateTimeFormatHelper;
import th.or.bdi.fund.util.ThaiCharWalker;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final documentCreatorService documentCreatorService;
    private final JasperExporter jasperExporter;
    private final GrantApplicationRepository grantApplicationRepository;
    private final VotingAgendaItemRepository votingAgendaItemRepository;

    public byte[] getApprovalDocument(Long grantApplicationId, String extension) {
        try {
            ApprovalDocumentParam param = this.getApprovalDocumentParam(grantApplicationId);
            JasperPrint[] prints = documentCreatorService.createApprovalDocument(param);
            if (extension.equals("PDF")) {
                return jasperExporter.exportAsPDF(prints);
            } else {
                return jasperExporter.exportAsDOCX(prints);
            }

        } catch (BaseNotFoundException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BaseInternalServerErrorException(e.getMessage());
        }
    }

    private ApprovalDocumentParam getApprovalDocumentParam(Long grantApplicationId) {

        GrantApplicationJpa grant = grantApplicationRepository.findById(grantApplicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound"));

        VotingAgendaItemJpa votingAgenda = votingAgendaItemRepository
                .findFinalVoteByProjectId(grant.getProject().getId()).orElse(null);

        String nameAuthorizedSign = getAuthorizedSignName(grant);

        ApprovalDocumentParam param = ApprovalDocumentParam.builder()
                .esarabun(ThaiCharWalker.toThaiNumberString(grant.getESarabun()))
                .esarabunDate(ThaiCharWalker
                        .toThaiNumberString(DateTimeFormatHelper.documentDateFormatter.format(grant.getESarabunDate())))
                .projectName(ThaiCharWalker.toThaiNumberString(grant.getProject().getProjectFullName()))
                .agendaNo(ThaiCharWalker.toThaiNumberString("12/2567"))
                .agendaDate(ThaiCharWalker.toThaiNumberString(
                        DateTimeFormatHelper.documentDateFormatter.format(votingAgenda.getCertificationAt())))
                .nameAuthorizedSign(ThaiCharWalker.toThaiNumberString(nameAuthorizedSign))
                .duedate(ThaiCharWalker.toThaiNumberString("15"))
                .department(ThaiCharWalker
                        .toThaiNumberString(OrganizationCodeEnum.valueOf(grant.getApplicationCode().substring(0, 3))
                                .getDescription()))
                .name(ThaiCharWalker.toThaiNumberString("อังคณา"))
                .tel(ThaiCharWalker.toThaiNumberString("0 2480 4833 ต่อ 9547"))
                .email(ThaiCharWalker.toThaiNumberString("angkhana.pr@bdi.or.th"))
                .build();

        return param;

    }

    private String getAuthorizedSignName(GrantApplicationJpa grant) {
        if (grant.getRegistrationMode().equals(EntityType.LEGAL_ENTITY.name())) {
            return grant.getCompany().getCompanyNameTh();
        } else {
            return grant.getUser().getDisplayName();
        }
    }

}
