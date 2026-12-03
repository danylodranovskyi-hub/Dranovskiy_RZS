package com.example.games.mongo;

import com.example.games.repository.GameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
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
class CommentApiIntegrationTest {

    @Container static MongoDBContainer mongo = new MongoDBContainer("mongo:7");
    @Container static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired TestRestTemplate rest;
    @Autowired CommentRepository commentRepository;
    @Autowired GameJpaRepository gameRepository;

    @BeforeEach
    void clean() { commentRepository.deleteAll(); }

    @Test
    void addAndList_roundTrip() {
        Long gameId = gameRepository.findAll().get(0).getId();
        rest.postForEntity("/api/games/" + gameId + "/comments", new CommentRequest("Alice", "Great game"), CommentResponse.class);
        rest.postForEntity("/api/games/" + gameId + "/comments", new CommentRequest("Bob", "Nice"), CommentResponse.class);

        ResponseEntity<CommentResponse[]> resp = rest.getForEntity("/api/games/" + gameId + "/comments", CommentResponse[].class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).hasSize(2);
    }

    @Test
    void add_toMissingGame_returns404() {
        ResponseEntity<Map> resp = rest.postForEntity("/api/games/9999/comments", new CommentRequest("Alice", "Hi"), Map.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(commentRepository.count()).isZero();
    }
}
