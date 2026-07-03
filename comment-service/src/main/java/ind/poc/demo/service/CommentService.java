package ind.poc.demo.service;

import ind.poc.demo.data.database.Comment;
import ind.poc.demo.data.database.CommentsCount;
import ind.poc.demo.repository.CommentsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentsRepository commentsRepository;
    private final MongoTemplate mongoTemplate;

    public void addProductComment(List<Comment> newComments){
        mongoTemplate.insert(newComments, Comment.class);
    }

    public List<CommentsCount> getCommentsCounts(List<String> productIds){
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("productId").in(productIds)),
                Aggregation.group("productId").count().as("commentsCount")
        );
        return mongoTemplate.aggregate(aggregation, Comment.class, CommentsCount.class).getMappedResults();
    }

    public List<Comment> getComments(List<String> productIds){
        return commentsRepository.findByProductIdIn(productIds);
    }

    public Page<Comment> getComments(String productId, int page, int size){
        Sort sort = Sort.unsorted();
        Pageable pageable = PageRequest.of(page, size, sort);
        return commentsRepository.findByProductId(productId, pageable);
    }
}
