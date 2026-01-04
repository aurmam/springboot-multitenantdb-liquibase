package lt.aurmam.tutorial.databases.repository.audit;

import lt.aurmam.tutorial.databases.entity.audit.JobHistory;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobHistoryRepository extends ListCrudRepository<JobHistory, Long> {
}
