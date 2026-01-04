package lt.aurmam.tutorial.databases.repository.master;

import lt.aurmam.tutorial.databases.entity.master.Product;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends ListCrudRepository<Product, Long> {
}
