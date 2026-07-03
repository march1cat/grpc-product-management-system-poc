package ind.poc.demo.service;

import ind.poc.demo.data.database.Product;
import ind.poc.demo.data.database.ProductsHistory;
import ind.poc.demo.repository.ProductsHistoryRepository;
import ind.poc.demo.repository.ProductsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductsRepository productsRepository;
    private final ProductsHistoryRepository productsHistoryRepository;

    public void addNewProduct(String name, String introduction){
        var newData = Product.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .introduction(introduction)
                .build();
        productsRepository.save(newData);
    }

    @Transactional
    public void updateIntro(String id, String newIntro){
        final Optional<Product> productOpt = productsRepository.findById(id);
        if(productOpt.isPresent()){
            var target = productOpt.get();
            var backup = ProductsHistory.builder()
                    .productId(target.getId())
                    .version(target.getVersion())
                    .name(target.getName())
                    .introduction(target.getIntroduction())
                    .build();
            target.setIntroduction(newIntro);
            productsRepository.save(target);
            productsHistoryRepository.save(backup);
        } else {
            throw new RuntimeException("Product not exist!!, id: " + id);
        }
    }


    public Product getProduct(String productId){
        final Optional<Product> optById = productsRepository.findById(productId);
        return optById.isPresent() ? optById.get() : null;
    }

    public List<Product> getActiveProducts (){
        return productsRepository.findByIsDeleted(false);
    }
}
