package com.test.similar.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    WebClient webClient(@Value("${external.api.base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}

record ProductDetail(String id, String name, Double price, Boolean availability) {}

@RestController
@RequestMapping("/product/{productId}/similar")
class SimilarController {

    private static final Duration PRODUCT_TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    SimilarController(WebClient webClient) {
        this.webClient = webClient;
    }

    @GetMapping
    Mono<List<ProductDetail>> getSimilar(@PathVariable String productId) {
        return webClient.get()
            .uri("/product/{id}/similarids", productId)
            .retrieve()
            .onStatus(status -> status.value() == 404,
                resp -> Mono.error(new ProductNotFoundException()))
            .bodyToFlux(String.class)
            .flatMap(id -> fetchProduct(id))
            .collectList();
    }

    private Mono<ProductDetail> fetchProduct(String id) {
        return webClient.get()
            .uri("/product/{id}", id)
            .retrieve()
            .onStatus(status -> !status.is2xxSuccessful(), resp -> Mono.empty())
            .bodyToMono(ProductDetail.class)
            .timeout(PRODUCT_TIMEOUT)
            .onErrorResume(e -> Mono.empty());
    }
}

@ResponseStatus(HttpStatus.NOT_FOUND)
class ProductNotFoundException extends RuntimeException {}