package ind.poc.demo.repository;

import ind.poc.demo.data.database.ProductsHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductsHistoryRepository extends MongoRepository<ProductsHistory, String> {
}
