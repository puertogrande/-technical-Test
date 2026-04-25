package com.test.similar.infrastructure.in.http;

import com.test.similar.domain.model.ProductDetail;
import com.test.similar.domain.port.in.GetSimilarProductsUseCase;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.List;

@RestController
@RequestMapping("/product/{productId}/similar")
public class SimilarProductsController {

    private final GetSimilarProductsUseCase getSimilarProductsUseCase;

    public SimilarProductsController(GetSimilarProductsUseCase getSimilarProductsUseCase) {
        this.getSimilarProductsUseCase = getSimilarProductsUseCase;
    }

    @GetMapping
    public Mono<List<ProductDetail>> getSimilar(@PathVariable String productId) {
        return getSimilarProductsUseCase.execute(productId);
    }
}
