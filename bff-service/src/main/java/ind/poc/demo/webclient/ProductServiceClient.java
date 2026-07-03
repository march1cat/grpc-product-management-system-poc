package ind.poc.demo.webclient;


import ind.poc.demo.grpc.product.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class ProductServiceClient {

    @GrpcClient("product-service")
    private ProductServiceGrpc.ProductServiceBlockingStub productServiceBlockingStub;
    @CircuitBreaker(name = "productService", fallbackMethod = "getAllProductsFallback")
    public List<ProductInfo> getAllProducts(){
        ListProductsRequest request = ListProductsRequest.newBuilder().build();
        final ListProductsResponse listProductsResponse = productServiceBlockingStub.listProducts(request);
        return listProductsResponse.getProductsList();
    }
    @CircuitBreaker(name = "productService", fallbackMethod = "getProductFallback")
    public ProductInfo getProduct(String productId){
        final GetProductRequest request = GetProductRequest.newBuilder()
                .setId(productId)
                .build();
        return productServiceBlockingStub.getProduct(request);
    }


    public List<ProductInfo> getAllProductsFallback(StatusRuntimeException e) {
        log.error("gRPC 呼叫失敗（getAllProducts），觸發熔斷或降級機制。錯誤原因: {}", e.getMessage());
        // 回傳空列表，避免前端崩潰
        return Collections.emptyList();
    }

    public ProductInfo getProductFallback(String productId, StatusRuntimeException e) {
        log.error("gRPC 呼叫失敗（getProduct, ID: {}），錯誤原因: {}", productId, e.getMessage());
        // 回傳一個帶有預設錯誤資訊的 Dummy 物件
        return ProductInfo.newBuilder()
                .setId(productId)
                .setName("暫時無法取得商品資訊")
                .build();
    }



}
