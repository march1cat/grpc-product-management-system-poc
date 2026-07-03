package ind.poc.demo.data.database;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "productsHistory")
@Builder
@AllArgsConstructor
@Data
public class ProductsHistory {

    @Id
    private String id;
    private String productId;
    private int version;
    private String name;
    private String introduction;
    @LastModifiedDate
    private Instant updateTime;
}
