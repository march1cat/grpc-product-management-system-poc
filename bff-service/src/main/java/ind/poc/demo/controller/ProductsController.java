package ind.poc.demo.controller;

import ind.poc.demo.data.DataOperateResult;
import ind.poc.demo.data.PageResult;
import ind.poc.demo.data.ProductComment;
import ind.poc.demo.data.ProductInformation;
import ind.poc.demo.grpc.comment.*;
import ind.poc.demo.grpc.product.ProductInfo;
import ind.poc.demo.webclient.CommentServiceClient;
import ind.poc.demo.webclient.ProductServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductsController {

    private final ProductServiceClient productServiceClient;
    private final CommentServiceClient commentServiceClient;

    @GetMapping("/all")
    public List<ProductInformation> getAllProducts() {
        final List<ProductInformation> productInformations = productServiceClient.getAllProducts().stream().map(p -> ProductInformation.builder()
                .id(p.getId())
                .name(p.getName())
                .intro(p.getIntroduction())
                .build()).collect(Collectors.toList());
        final List<String> productIds = productInformations.stream().map(ProductInformation::getId).toList();
        final GetCommentsCountResponse commentsCount = commentServiceClient.getCommentsCount(productIds);
        final Map<String, Integer> productCounts = commentsCount.getProductsList().stream().collect(Collectors.toMap(ProductCommentsCount::getProductId, ProductCommentsCount::getCommentsCount));
        productInformations.forEach(p -> {
            if (productCounts.get(p.getId()) != null) {
                p.setCommentsCount(productCounts.get(p.getId()));
            }
        });
        return productInformations;
    }


    @GetMapping("/{productId}")
    public ResponseEntity<ProductInformation> getProduct(@PathVariable("productId") String productId) {
        try {
            final ProductInfo product = productServiceClient.getProduct(productId);
            final GetCommentsResponse commentsResponse = commentServiceClient.getComments(productId);
            final ProductInformation productInformation = ProductInformation.builder()
                    .name(product.getName())
                    .id(product.getId())
                    .intro(product.getIntroduction())
                    .build();
            if (!commentsResponse.getProductsList().isEmpty()) {
                final List<ProductComment> list = commentsResponse.getProductsList().get(0).getCommentsList().stream().map(c -> {
                    return ProductComment.builder()
                            .subject(c.getSubject())
                            .content(c.getContent())
                            .build();
                }).toList();
                productInformation.setComments(list);
                productInformation.setCommentsCount(list.size());
            } else {
                productInformation.setComments(List.of());
            }
            return ResponseEntity.ok().body(productInformation);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{productId}/comments")
    public DataOperateResult addProductComments(@PathVariable("productId") String productId, @RequestBody List<ProductComment> comments) {
        try {
            productServiceClient.getProduct(productId);
            final AddCommentRequest request = AddCommentRequest.newBuilder()
                    .setProductId(productId)
                    .addAllComments(comments.stream().map(c -> {
                        return ItemComment.newBuilder()
                                .setSubject(c.getSubject())
                                .setContent(c.getContent())
                                .build();
                    }).toList())
                    .build();
            final OperationResponse operationResponse = commentServiceClient.addComments(request);
            return DataOperateResult.builder()
                    .isSuccess(operationResponse.getIsSuccess() == 1)
                    .error(operationResponse.getMessage())
                    .build();
        } catch (Exception e) {
            return DataOperateResult.builder()
                    .isSuccess(false)
                    .error(e.getMessage())
                    .build();
        }
    }

    @GetMapping("/{productId}/pages")
    public ResponseEntity<PageResult<ProductComment>> getPageComments(@PathVariable("productId") String productId, @PageableDefault(page = 0, size = 10, sort = "id", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        try {
            final GetPageableDataByProductIdResponse pageableComments = commentServiceClient.getPageableComments(productId, pageable.getPageNumber(), pageable.getPageSize());
            final List<ProductComment> comments = pageableComments.getCommentsList().stream().map(
                    comment -> ProductComment.builder()
                            .subject(comment.getSubject())
                            .content(comment.getContent())
                            .build()
            ).collect(Collectors.toList());
            final PageImpl<ProductComment> pageImpl = new PageImpl<>(comments, pageable, pageableComments.getTotalComments());
            return ResponseEntity.ok().body(new PageResult<>(pageImpl));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

}
