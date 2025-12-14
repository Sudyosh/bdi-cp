package th.or.bdi.fund.service.document.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApprovalDocumentParam {
    private String esarabun;
    private String esarabunDate;

    private String projectName;
    private String nameAuthorizedSign;
    private String agendaNo;
    private String agendaDate;
    private String duedate;

    private String department;
    private String name;
    private String tel;
    private String email;

}
