package com.test.similar.infrastructure.in.http;

import com.test.similar.domain.model.ProductDetail;
import com.test.similar.domain.port.in.GetSimilarProductsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.Mockito.when;

@WebFluxTest(SimilarProductsController.class)
class SimilarProductsControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private GetSimilarProductsUseCase getSimilarProductsUseCase;

    @Test
    void getSimilar_returns200WithProducts_whenSimilarProductsExist() {
        List<ProductDetail> products = List.of(
                new ProductDetail("2", "Dress", 19.99, true),
                new ProductDetail("3", "Blazer", 29.99, false)
        );
        when(getSimilarProductsUseCase.execute("1")).thenReturn(Mono.just(products));

        webTestClient.get()
                .uri("/product/1/similar")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductDetail.class)
                .hasSize(2)
                .contains(products.get(0), products.get(1));
    }

    @Test
    void getSimilar_returns200WithEmptyList_whenNoSimilarProducts() {
        when(getSimilarProductsUseCase.execute("1")).thenReturn(Mono.just(List.of()));

        webTestClient.get()
                .uri("/product/1/similar")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductDetail.class)
                .hasSize(0);
    }

    @Test
    void getSimilar_returns404_whenProductNotFound() {
        when(getSimilarProductsUseCase.execute("99"))
                .thenReturn(Mono.error(new ProductNotFoundException()));

        webTestClient.get()
                .uri("/product/99/similar")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }
}
