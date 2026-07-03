package ind.poc.demo.data.database;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("comments")
@Data
@Builder
@AllArgsConstructor
public class Comment {

    @Id
    private String id;
    private String productId;
    private String subject;
    private String content;
    @LastModifiedDate
    private Instant updateTime;
    @Version
    private int version;
}
