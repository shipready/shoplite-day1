package com.shoplite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class SmokeTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("shoplite")
            .withUsername("shoplite")
            .withPassword("shoplite");

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.data.mongodb.uri", () -> mongo.getReplicaSetUrl("shoplite"));
    }

    @LocalServerPort int port;
    @Autowired TestRestTemplate http;

    @Test
    void health_and_catalog_work() {
        var health = http.getForEntity("http://localhost:" + port + "/health", Map.class);
        assertThat(health.getStatusCode().is2xxSuccessful()).isTrue();

        var products = http.getForEntity("http://localhost:" + port + "/catalog", Object[].class);
        assertThat(products.getStatusCode().is2xxSuccessful()).isTrue();
    }
}