package com.test.similar.infrastructure.out.http;

import com.test.similar.domain.model.ProductDetail;
import com.test.similar.domain.port.out.ProductRepository;
import com.test.similar.infrastructure.in.http.ProductNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;

@Component
public class ExternalProductRepository implements ProductRepository {

    private static final Duration PRODUCT_TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    public ExternalProductRepository(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Flux<String> findSimilarIds(String productId) {
        return webClient.get()
                .uri("/product/{id}/similarids", productId)
                .retrieve()
                .onStatus(status -> status.value() == 404,
                        resp -> Mono.error(new ProductNotFoundException()))
                .bodyToMono(String[].class)
                .flatMapMany(Flux::fromArray);
    }

    @Override
    public Mono<ProductDetail> findById(String id) {
        return webClient.get()
                .uri("/product/{id}", id)
                .retrieve()
                .onStatus(status -> !status.is2xxSuccessful(), resp -> Mono.empty())
                .bodyToMono(ProductDetail.class)
                .timeout(PRODUCT_TIMEOUT)
                .onErrorResume(e -> Mono.empty());
    }
}
