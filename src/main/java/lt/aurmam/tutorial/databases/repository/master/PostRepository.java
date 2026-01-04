package lt.aurmam.tutorial.databases.repository.master;

import lt.aurmam.tutorial.databases.entity.master.Posts;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends ListCrudRepository<Posts, Long> {
}
