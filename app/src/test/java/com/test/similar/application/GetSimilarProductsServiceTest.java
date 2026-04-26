package com.test.similar.application;

import com.test.similar.domain.model.ProductDetail;
import com.test.similar.domain.port.out.ProductRepository;
import com.test.similar.infrastructure.in.http.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetSimilarProductsServiceTest {

    @Mock
    private ProductRepository productRepository;

    private GetSimilarProductsService service;

    @BeforeEach
    void setUp() {
        service = new GetSimilarProductsService(productRepository);
    }

    @Test
    void execute_returnsListOfProductDetails_whenSimilarIdsExist() {
        ProductDetail p1 = new ProductDetail("2", "Dress", 19.99, true);
        ProductDetail p2 = new ProductDetail("3", "Blazer", 29.99, false);

        when(productRepository.findSimilarIds("1")).thenReturn(Flux.just("2", "3"));
        when(productRepository.findById("2")).thenReturn(Mono.just(p1));
        when(productRepository.findById("3")).thenReturn(Mono.just(p2));

        StepVerifier.create(service.execute("1"))
                .expectNextMatches(list -> list.size() == 2 && list.containsAll(List.of(p1, p2)))
                .verifyComplete();
    }

    @Test
    void execute_returnsEmptyList_whenNoSimilarIdsExist() {
        when(productRepository.findSimilarIds("1")).thenReturn(Flux.empty());

        StepVerifier.create(service.execute("1"))
                .expectNextMatches(List::isEmpty)
                .verifyComplete();
    }

    @Test
    void execute_propagatesError_whenProductNotFound() {
        when(productRepository.findSimilarIds("99")).thenReturn(Flux.error(new ProductNotFoundException()));

        StepVerifier.create(service.execute("99"))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    void execute_skipsProduct_whenFindByIdReturnsEmpty() {
        ProductDetail p1 = new ProductDetail("2", "Dress", 19.99, true);

        when(productRepository.findSimilarIds("1")).thenReturn(Flux.just("2", "3"));
        when(productRepository.findById("2")).thenReturn(Mono.just(p1));
        when(productRepository.findById("3")).thenReturn(Mono.empty());

        StepVerifier.create(service.execute("1"))
                .expectNextMatches(list -> list.size() == 1 && list.contains(p1))
                .verifyComplete();
    }
}
