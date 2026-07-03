package ind.poc.demo.controller;

import ind.poc.demo.data.database.Product;
import ind.poc.demo.grpc.product.*;
import ind.poc.demo.service.ProductService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
public class ProductController extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductService productService;
    @Override
    public void createProduct(CreateProductRequest request, StreamObserver<OperationResponse> responseObserver) {
        try {
            productService.addNewProduct(request.getName(), request.getIntroduction());
            responseObserver.onNext(OperationResponse.newBuilder()
                    .setIsSuccess(1)
                    .build());
        } catch (Exception e) {
            responseObserver.onNext(OperationResponse.newBuilder()
                    .setIsSuccess(0)
                    .setMessage(e.getMessage())
                    .build());
        }
        responseObserver.onCompleted();
    }

    @Override
    public void updateIntro(UpdateIntroRequest request, StreamObserver<OperationResponse> responseObserver) {
        try {
            productService.updateIntro(request.getId(), request.getNewIntro());
            responseObserver.onNext(OperationResponse.newBuilder()
                    .setIsSuccess(1)
                    .build());
        } catch (Exception e) {
            responseObserver.onNext(OperationResponse.newBuilder()
                    .setIsSuccess(0)
                    .setMessage(e.getMessage())
                    .build());
        }
        responseObserver.onCompleted();
    }

    @Override
    public void listProducts(ListProductsRequest request, StreamObserver<ListProductsResponse> responseObserver) {
        try {
            var activeProducts = productService.getActiveProducts();
            var result = activeProducts.stream().map(p -> ProductInfo.newBuilder()
                    .setId(p.getId())
                    .setName(p.getName())
                    .setIntroduction(p.getIntroduction())
                    .build()).collect(Collectors.toList());
            responseObserver.onNext(ListProductsResponse.newBuilder()
                    .addAllProducts(result)
                    .build());
            responseObserver.onCompleted();
        } catch (Exception e){
            responseObserver.onError(e);
        }
    }

    @Override
    public void getProduct(GetProductRequest request, StreamObserver<ProductInfo> responseObserver) {
        try {
            final Product product = productService.getProduct(request.getId());
            if (product != null){
                responseObserver.onNext(ProductInfo.newBuilder()
                                .setId(product.getId())
                                .setIntroduction(product.getIntroduction())
                                .setName(product.getName())
                        .build());
            } else {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("找不到商品 ID: " + request.getId())
                                .asRuntimeException()
                );
            }
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }

    }
}
