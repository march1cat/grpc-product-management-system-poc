package ind.poc.demo.webclient;

import ind.poc.demo.grpc.comment.*;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceClient {
    @GrpcClient("comment-service")
    private CommentServiceGrpc.CommentServiceBlockingStub commentServiceBlockingStub;

    public OperationResponse addComments(AddCommentRequest request){
        return commentServiceBlockingStub.addComments(request);
    }

    public GetCommentsCountResponse getCommentsCount(List<String> productIds){
        return commentServiceBlockingStub.getCommentsCount(GetDataByProductIdsRequest.newBuilder()
                        .addAllProductIds(productIds)
                .build());
    }

    public GetCommentsResponse getComments(String productId){
        GetDataByProductIdsRequest request = GetDataByProductIdsRequest.newBuilder()
                .addProductIds(productId)
                .build();
        return commentServiceBlockingStub.getComments(request);
    }

    public GetPageableDataByProductIdResponse getPageableComments(String productId, int page, int size){
        final GetPageableDataByProductIdRequest request = GetPageableDataByProductIdRequest.newBuilder()
                .setProductId(productId)
                .setPage(page)
                .setSize(size)
                .build();
        return commentServiceBlockingStub.getPageComments(request);
    }

}
