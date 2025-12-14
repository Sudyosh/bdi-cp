package th.or.bdi.fund.domain.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.repository.GrantApplicationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationCodeGeneratorService {
    private final GrantApplicationRepository grantApplicationsRepository;

    public String generateApplicationCode(String projectCode) {
        // Application code format ORG-XXX-YYYY-XXX

        if (projectCode == null || projectCode.isEmpty()) {
            throw new BaseBadRequestException("error.project.code.required");
        }

        Optional<String> lastCode = grantApplicationsRepository.findMaxApplicationCodeByProjectCode(projectCode);
        // last code == GGG-012-2568-001

        if (lastCode.isPresent()) {
            log.info("lastCode: {}", lastCode.get());
            int nextSequence = extractNextSequence(lastCode.get());
            return String.format("%s-%03d", projectCode, nextSequence);
        }
        return String.format("%s-%03d", projectCode, 1);
    }

    private int extractNextSequence(String lastCode) {
        if (lastCode == null || lastCode.isEmpty()) {
            return 1;
        }
        // lastCode เช่น GGG-012-2568-001 → แยกส่วนสุดท้ายออก
        String parts = lastCode.split("-")[3];
        log.info("parts: {}", parts);
        try {
            return Integer.parseInt(parts) + 1;
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
