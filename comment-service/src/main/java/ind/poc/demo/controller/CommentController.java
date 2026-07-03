package ind.poc.demo.controller;

import ind.poc.demo.data.database.Comment;
import ind.poc.demo.data.database.CommentsCount;
import ind.poc.demo.grpc.comment.*;
import ind.poc.demo.service.CommentService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
public class CommentController extends CommentServiceGrpc.CommentServiceImplBase {

    private final CommentService commentService;
    @Override
    public void addComments(AddCommentRequest request, StreamObserver<OperationResponse> responseObserver) {
        try {
            commentService.addProductComment(request.getCommentsList().stream().map(c -> Comment.builder()
                    .id(UUID.randomUUID().toString())
                    .productId(request.getProductId())
                    .subject(c.getSubject())
                    .content(c.getContent())
                    .build()).collect(Collectors.toList()));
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
    public void getCommentsCount(GetDataByProductIdsRequest request, StreamObserver<GetCommentsCountResponse> responseObserver) {
        try {
            final List<CommentsCount> commentsCounts = commentService.getCommentsCounts(request.getProductIdsList().stream().collect(Collectors.toList()));
            final GetCommentsCountResponse responseData = GetCommentsCountResponse.newBuilder()
                    .addAllProducts(commentsCounts.stream().map(c -> {
                        return ProductCommentsCount.newBuilder()
                                .setProductId(c.getProductId())
                                .setCommentsCount(c.getCommentsCount())
                                .build();
                    }).toList()).build();
            responseObserver.onNext(responseData);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }

    }

    @Override
    public void getComments(GetDataByProductIdsRequest request, StreamObserver<GetCommentsResponse> responseObserver) {
        try {
            final List<Comment> comments = commentService.getComments(request.getProductIdsList().stream().collect(Collectors.toList()));
            Map<String, List<Comment>> commentsByProductId = comments.stream().collect(Collectors.groupingBy(Comment::getProductId));
            List<ProductComments> productCommentsList = commentsByProductId.entrySet().stream()
                    .map(entry -> {
                        String productId = entry.getKey();
                        List<Comment> commentList = entry.getValue();

                        // 將 Java 的 Comment 物件轉為 Protobuf 的 Comment 訊息型態（假設名稱為 CommentMessage）
                        List<ItemComment> grpcComments = commentList.stream()
                                .map(c -> ItemComment.newBuilder()
                                        .setSubject(c.getSubject())
                                        .setContent(c.getContent())
                                        // 如果有時間或版號欄位，記得在此一併轉換設定
                                        .build())
                                .collect(Collectors.toList());

                        return ProductComments.newBuilder()
                                .setProductId(productId)
                                .addAllComments(grpcComments)
                                .build();
                    })
                    .collect(Collectors.toList());
            responseObserver.onNext(GetCommentsResponse.newBuilder()
                    .addAllProducts(productCommentsList)
                    .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void getPageComments(GetPageableDataByProductIdRequest request, StreamObserver<GetPageableDataByProductIdResponse> responseObserver) {
        try {
            final Page<Comment> comments = commentService.getComments(request.getProductId(), request.getPage(), request.getSize());
            responseObserver.onNext(GetPageableDataByProductIdResponse.newBuilder()
                            .setTotalPages(comments.getTotalPages())
                            .setTotalComments(comments.getTotalElements())
                            .addAllComments(comments.getContent().stream().map(
                                    comment -> ItemComment.newBuilder()
                                            .setSubject(comment.getSubject())
                                            .setContent(comment.getContent())
                                            .build()
                            ).toList())
                    .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}
