package th.or.bdi.fund.service.document;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import th.or.bdi.fund.service.document.dto.DocumentElement;
import th.or.bdi.fund.service.document.dto.FormalDocumentCreateMeta;

@Slf4j
@Service
@RequiredArgsConstructor
public class JasperDocumentCreator {

    public enum META_TYPE {
        HEADER,
        CONTENT,
        SIGN,
        FOOTER,
    }

    public JasperPrint createJasperFormalDocument(final FormalDocumentCreateMeta formalDocumentCreateMeta) {
        try {
            JasperPrint finalDocument = combineToDocumentWrapper(formalDocumentCreateMeta);
            return finalDocument;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public JasperPrint createStaticJasper(String jasperFilePath) throws JRException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(jasperFilePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("File not found! " + jasperFilePath);
            }
            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(inputStream);
            JasperPrint remarkDocument = JasperFillManager.fillReport(jasperReport, null, new JREmptyDataSource());
            return remarkDocument;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Could not load report", e);
        }

    }

    public DocumentElement createBasePrint(DocumentElement documentElement, META_TYPE metaType)
            throws IOException, JRException {
        if (metaType != META_TYPE.CONTENT) {
            return null;
        }

        var path = "jasper/approval_letter/approval.jrxml";
        InputStream template = new ClassPathResource(path)
                .getInputStream();
        JasperReport jasperReport = JasperCompileManager.compileReport(template);
        documentElement.setJasperReport(jasperReport);
        return documentElement;
    }

    protected JasperPrint combineToDocumentWrapper(FormalDocumentCreateMeta meta) throws JRException {
        var jasperReport = meta.getContent().getJasperReport();

        meta.getContent().getParameters().put("Header", meta.getHeader().getJasperReport());
        meta.getContent().getParameters().put("HeaderParam", meta.getHeader().getParameters());
        meta.getContent().getParameters().put("Sign", meta.getSignFooter().getJasperReport());
        meta.getContent().getParameters().put("SignParam", meta.getSignFooter().getParameters());
        meta.getContent().getParameters().put("Footer", meta.getFooter().getJasperReport());
        meta.getContent().getParameters().put("FooterParam", meta.getFooter().getParameters());

        return JasperFillManager.fillReport(jasperReport, meta.getContent().getParameters(), new JREmptyDataSource());
    }

}
