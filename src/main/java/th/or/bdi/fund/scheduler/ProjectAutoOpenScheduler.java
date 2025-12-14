package th.or.bdi.fund.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStep;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.repository.ProjectRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProjectAutoOpenScheduler {

    private final ProjectRepository projectRepository;

    @Scheduled(cron = "0 */1 * * * *")
    @Transactional
    public void openProjectsWhenRegistrationStarts() {
        log.info("Starting project auto-open scheduler");
        LocalDateTime now = LocalDateTime.now();
        log.info("Current time: {}", now);
        List<ProjectJpa> projects = projectRepository.findProjectsReadyForRegistration(
                ProjectStatus.Status.WAITING_FOR_REGISTRATION,
                ProjectStep.Step.NONE,
                now);

        if (projects.isEmpty()) {
            log.info("No projects ready for registration");
            return;
        }

        log.info("Auto-opening {} project(s) ready for registration", projects.size());
        projects.forEach(project -> {
            log.info("Auto-opening project: {}", project.getId());
            project.setStatus(ProjectStatus.Status.OPEN);
            project.setStep(ProjectStep.Step.REGISTRATION_OPEN);
        });
        projectRepository.saveAll(projects);

        log.info("Auto-opened {} project(s) ready for registration", projects.size());
    }
}
