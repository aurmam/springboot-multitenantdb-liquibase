package lt.aurmam.tutorial.databases.service;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
class PostFetchScheduler {

    final PostFetchService postFetchService;
    private final JobHistoryService jobHistoryService;

    PostFetchScheduler(PostFetchService postFetchService, JobHistoryService jobHistoryService) {
        this.postFetchService = postFetchService;
        this.jobHistoryService = jobHistoryService;
    }

    @Scheduled(cron = "0 */1 * ? * *")
    @SchedulerLock(name = "fetchPosts_every_minute", lockAtLeastFor = "15s", lockAtMostFor = "50s")
    void fetchPosts() {
        var audit = jobHistoryService.recordStart("fetchPosts_every_minute");
        log.info("Executing scheduled task on this member at {}", LocalDateTime.now());
        try {
            postFetchService.fetchPosts();
            jobHistoryService.recordSuccess(audit.getId());
        } catch (Exception e) {
            log.error("Error during scheduled task execution", e);
            jobHistoryService.recordFailure(audit.getId(), e.getMessage());
        }
    }
}
