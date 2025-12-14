package th.or.bdi.fund.service.document.dto;

import java.util.HashMap;

import lombok.Getter;
import lombok.Setter;
import net.sf.jasperreports.engine.JasperReport;

@Getter
@Setter
public class DocumentElement {

    private String templateName;
    private JasperReport jasperReport;
    private HashMap<String, Object> parameters = new HashMap<>();

}
