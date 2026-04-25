package com.test.similar.domain.port.in;

import com.test.similar.domain.model.ProductDetail;
import reactor.core.publisher.Mono;
import java.util.List;

public interface GetSimilarProductsUseCase {
    Mono<List<ProductDetail>> execute(String productId);
}
