package th.or.bdi.fund.scheduler;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.service.votingagenda.VotingAgendaService;

@Slf4j
@Component
@RequiredArgsConstructor
public class VotingAgendaScheduler {
    private final VotingAgendaService votingAgendaService;

    @Scheduled(cron = "0 0/1 * * * *")
    public void processVotingAgendaChangeStatusToPendingVoting() {
        log.info("Starting voting agenda scheduler... at {}", LocalDateTime.now());
        votingAgendaService.jobChangeStatusToPendingVoting();
        log.info("Voting agenda scheduler completed at {}", LocalDateTime.now());
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void processCertificationDueDate() {
        log.info("Starting certification due date scheduler... at {}", LocalDateTime.now());
        votingAgendaService.jobChangeStatusToCertificationCompleted();
        log.info("Certification due date scheduler completed at {}", LocalDateTime.now());
    }
}
