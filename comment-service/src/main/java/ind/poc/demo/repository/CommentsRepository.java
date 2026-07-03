package ind.poc.demo.repository;

import ind.poc.demo.data.database.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentsRepository extends MongoRepository<Comment, String> {

    List<Comment> findByProductIdIn(List<String> productIds);
    Page<Comment> findByProductId(String productId, Pageable pageable);
}
