package com.test.similar.application;

import com.test.similar.domain.model.ProductDetail;
import com.test.similar.domain.port.in.GetSimilarProductsUseCase;
import com.test.similar.domain.port.out.ProductRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
public class GetSimilarProductsService implements GetSimilarProductsUseCase {

    private final ProductRepository productRepository;

    public GetSimilarProductsService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Mono<List<ProductDetail>> execute(String productId) {
        return productRepository.findSimilarIds(productId)
                .flatMap(productRepository::findById)
                .collectList();
    }
}
