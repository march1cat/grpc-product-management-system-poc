package ind.poc.demo.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ProductInformation {

    private String id;
    private String name;
    private String intro;
    private int commentsCount;
    private List<ProductComment> comments;
}
