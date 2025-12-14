package th.or.bdi.fund.service.document;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter;
import net.sf.jasperreports.export.SimpleDocxReportConfiguration;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;

@Service
public class JasperExporter {
    public byte[] exportAsPDF(JasperPrint jasperPrint) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            JasperExportManager.exportReportToPdfStream(jasperPrint, bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new BaseInternalServerErrorException(e.getMessage());
        }
    }

    public byte[] exportAsPDF(JasperPrint[] prints) throws JRException, IOException {
        JRPdfExporter exporter = new JRPdfExporter();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        exporter.setExporterInput(SimpleExporterInput.getInstance(Arrays.asList(prints)));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));

        exporter.exportReport();

        byte[] pdfBytes = outputStream.toByteArray();
        outputStream.close();

        return pdfBytes;
    }

    public byte[] exportAsDOCX(JasperPrint... prints) throws JRException, IOException {
        JRDocxExporter exporter = new JRDocxExporter();

        SimpleDocxReportConfiguration reportConfig = new SimpleDocxReportConfiguration();
        reportConfig.setFramesAsNestedTables(false);
        reportConfig.setFlexibleRowHeight(true);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        exporter.setExporterInput(SimpleExporterInput.getInstance(Arrays.asList(prints)));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
        exporter.setConfiguration(reportConfig);

        exporter.exportReport();

        byte[] bytes = outputStream.toByteArray();
        outputStream.close();

        return bytes;
    }

}
