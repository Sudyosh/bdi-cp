package th.or.bdi.fund.service.document;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import th.or.bdi.fund.service.document.JasperDocumentCreator.META_TYPE;
import th.or.bdi.fund.service.document.dto.ApprovalDocumentParam;
import th.or.bdi.fund.service.document.dto.DocumentElement;
import th.or.bdi.fund.service.document.dto.FormalDocumentCreateMeta;
import th.or.bdi.fund.util.ThaiCharWalker;

@Service
@RequiredArgsConstructor
public class documentCreatorService {
    private final JasperDocumentCreator jasperDocumentCreator;

    @Transactional
    public JasperPrint[] createApprovalDocument(ApprovalDocumentParam documentParams)
            throws JRException, IOException {
        FormalDocumentCreateMeta documentMeta = new FormalDocumentCreateMeta();
        var headerParams = getHeaderParams(documentParams);
        var contentParams = getContentParams(documentParams);
        var footerParams = getFooterParams(documentParams);

        var header = createFormalHeader(headerParams);
        var content = createFormalContent(contentParams);
        var signFooter = createFormalSignFooter();
        var footer = createFormalFooter(footerParams);

        setJasperReport(header, "approval_letter", META_TYPE.HEADER);
        setJasperReport(content, "approval_letter", META_TYPE.CONTENT);
        setJasperReport(signFooter, "approval_letter", META_TYPE.SIGN);
        setJasperReport(footer, "approval_letter", META_TYPE.FOOTER);

        documentMeta.setMeta(header, content, signFooter, footer);

        JasperPrint finalDocument = jasperDocumentCreator.createJasperFormalDocument(documentMeta);

        JasperPrint[] prints = new JasperPrint[] { finalDocument };

        return prints;
    }

    private void setJasperReport(DocumentElement documentElement, String moduleName, META_TYPE metaType)
            throws IOException, JRException {
        var path = switch (metaType) {
            case HEADER -> "jasper/" + moduleName + "/headers/header.jrxml";
            case CONTENT -> "jasper/" + moduleName + "/approval.jrxml";
            case SIGN -> "jasper/" + moduleName + "/footers/sign.jrxml";
            case FOOTER -> "jasper/" + moduleName + "/footers/footer.jrxml";
        };
        InputStream template = new ClassPathResource(path).getInputStream();
        JasperReport jasperReport = JasperCompileManager.compileReport(template);
        documentElement.setJasperReport(jasperReport);
    }

    private HashMap<String, Object> getHeaderParams(ApprovalDocumentParam documentParams) {
        HashMap<String, Object> params = new HashMap<String, Object>();
        params.put("esarabunDate", documentParams.getEsarabunDate());
        params.put("esarabun", ThaiCharWalker.toThaiNumberString(documentParams.getEsarabun()));
        return params;
    }

    private HashMap<String, Object> getContentParams(ApprovalDocumentParam documentParams) {
        HashMap<String, Object> params = new HashMap<String, Object>();
        params.put("projectName", documentParams.getProjectName());
        params.put("nameAuthorizedSign", documentParams.getNameAuthorizedSign());
        params.put("agendaNo", documentParams.getAgendaNo());
        params.put("agendaDate", documentParams.getAgendaDate());
        params.put("duedate", documentParams.getDuedate());
        return params;
    }

    private HashMap<String, Object> getFooterParams(ApprovalDocumentParam documentParams) {
        HashMap<String, Object> params = new HashMap<String, Object>();
        params.put("Name", documentParams.getName());
        params.put("Tel", documentParams.getTel());
        params.put("Email", documentParams.getEmail());
        params.put("Department", documentParams.getDepartment());
        return params;
    }

    private DocumentElement createFormalHeader(HashMap<String, Object> params) {
        DocumentElement header = new DocumentElement();
        header.setParameters(params);
        return header;
    }

    private DocumentElement createFormalContent(HashMap<String, Object> params) {
        DocumentElement content = new DocumentElement();
        content.setParameters(params);
        return content;
    }

    private DocumentElement createFormalSignFooter() {
        DocumentElement signFooter = new DocumentElement();
        var params = new HashMap<String, Object>();
        signFooter.setParameters(params);
        return signFooter;
    }

    private DocumentElement createFormalFooter(HashMap<String, Object> params) {
        DocumentElement footer = new DocumentElement();
        footer.setParameters(params);

        return footer;
    }

}
