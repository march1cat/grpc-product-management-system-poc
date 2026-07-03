package ind.poc.demo.data.database;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

@Data
@NoArgsConstructor
public class CommentsCount {
    @Id
    private String productId;
    private int commentsCount;
}
