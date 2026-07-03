package ind.poc.demo.repository;

import ind.poc.demo.data.database.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProductsRepository extends MongoRepository<Product, String> {
    List<Product> findByIsDeleted(boolean isDeleted);
}
