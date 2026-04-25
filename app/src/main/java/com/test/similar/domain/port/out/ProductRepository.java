package com.test.similar.domain.port.out;

import com.test.similar.domain.model.ProductDetail;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {
    Flux<String> findSimilarIds(String productId);
    Mono<ProductDetail> findById(String id);
}
