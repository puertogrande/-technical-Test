package com.test.similar.infrastructure.out.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.similar.domain.model.ProductDetail;
import com.test.similar.infrastructure.in.http.ProductNotFoundException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

class ExternalProductRepositoryTest {

    private MockWebServer mockWebServer;
    private ExternalProductRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        repository = new ExternalProductRepository(webClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void findSimilarIds_returnsIds_whenResponseIsOk() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("[\"2\",\"3\",\"4\"]")
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE));

        StepVerifier.create(repository.findSimilarIds("1"))
                .expectNext("2", "3", "4")
                .verifyComplete();
    }

    @Test
    void findSimilarIds_throwsProductNotFoundException_when404() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        StepVerifier.create(repository.findSimilarIds("99"))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    void findById_returnsProductDetail_whenResponseIsOk() throws Exception {
        ProductDetail product = new ProductDetail("2", "Dress", 19.99, true);
        mockWebServer.enqueue(new MockResponse()
                .setBody(objectMapper.writeValueAsString(product))
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE));

        StepVerifier.create(repository.findById("2"))
                .expectNextMatches(p -> p.id().equals("2") && p.name().equals("Dress"))
                .verifyComplete();
    }

    @Test
    void findById_returnsEmpty_whenResponseIsNon2xx() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        StepVerifier.create(repository.findById("2"))
                .verifyComplete();
    }

    @Test
    void findById_returnsEmpty_onTimeout() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"id\":\"2\",\"name\":\"Dress\",\"price\":19.99,\"availability\":true}")
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBodyDelay(6, java.util.concurrent.TimeUnit.SECONDS));

        StepVerifier.create(repository.findById("2"))
                .verifyComplete();
    }
}
