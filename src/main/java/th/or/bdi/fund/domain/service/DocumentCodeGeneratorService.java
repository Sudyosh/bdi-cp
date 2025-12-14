package th.or.bdi.fund.domain.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.OrganizationCodeEnum;
import th.or.bdi.fund.repository.ProjectRepository;

@Service
@RequiredArgsConstructor
public class DocumentCodeGeneratorService {

    private final ProjectRepository repository;

    public String generateProjectCode(OrganizationCodeEnum orgCode, Integer fiscalYear) {
        // ดึงรหัสสูงสุดของปีนั้นและ ORG นั้น
        String lastCode = repository.findMaxCodeByOrgAndYear(orgCode.name(), fiscalYear);
        int nextSeq = extractNextSequence(lastCode);

        // format: ORG-XXX-YYYY
        return String.format("%s-%03d-%d", orgCode, nextSeq, fiscalYear);
    }

    private int extractNextSequence(String lastCode) {
        if (lastCode == null || lastCode.isEmpty()) {
            return 1;
        }
        // lastCode เช่น GGG-012-2568 → แยกส่วนกลาง
        String[] parts = lastCode.split("-");
        try {
            return Integer.parseInt(parts[1]) + 1;
        } catch (Exception e) {
            return 1;
        }
    }
}
