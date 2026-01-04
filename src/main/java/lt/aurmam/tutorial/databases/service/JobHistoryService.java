package lt.aurmam.tutorial.databases.service;

import lt.aurmam.tutorial.databases.entity.audit.JobHistory;
import lt.aurmam.tutorial.databases.repository.audit.JobHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class JobHistoryService {

    private final JobHistoryRepository jobHistoryRepository;

    public JobHistoryService(JobHistoryRepository jobHistoryRepository) {
        this.jobHistoryRepository = jobHistoryRepository;
    }

    @Transactional(transactionManager = "auditDBTransactionManager")
    public JobHistory recordStart(String jobName) {
        JobHistory job = new JobHistory(
                null,
                jobName,
                LocalDateTime.now(),
                null,
                "RUNNING",
                System.getenv("HOSTNAME"), // Kubernetes Pod Name
                null);
        return jobHistoryRepository.save(job);
    }

    @Transactional(transactionManager = "auditDBTransactionManager")
    public void recordSuccess(Long id) {
        jobHistoryRepository.findById(id).ifPresent(job -> {
            JobHistory updated = new JobHistory(
                    job.getId(),
                    job.getJobName(),
                    job.getStartTime(),
                    LocalDateTime.now(),
                    "SUCCESS",
                    job.getExecutedBy(),
                    null);
            jobHistoryRepository.save(updated);
        });
    }

    @Transactional(transactionManager = "auditDBTransactionManager")
    public void recordFailure(Long id, String errorMessage) {
        jobHistoryRepository.findById(id).ifPresent(job -> {
            JobHistory updated = new JobHistory(
                    job.getId(),
                    job.getJobName(),
                    job.getStartTime(),
                    LocalDateTime.now(),
                    "FAILURE",
                    job.getExecutedBy(),
                    errorMessage);
            jobHistoryRepository.save(updated);
        });
    }
}
