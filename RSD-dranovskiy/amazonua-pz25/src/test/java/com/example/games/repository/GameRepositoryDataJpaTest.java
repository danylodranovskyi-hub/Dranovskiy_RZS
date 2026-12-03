package com.example.games.repository;

import com.example.games.domain.Game;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class GameRepositoryDataJpaTest {

    @Container
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r){
        r.add("spring.datasource.url", db::getJdbcUrl);
        r.add("spring.datasource.username", db::getUsername);
        r.add("spring.datasource.password", db::getPassword);
        r.add("spring.liquibase.enabled", () -> false);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    GameJpaRepository repository;

    @Test
    void search_findsByWord_notSubstring() {
        repository.save(new Game(null, "Space Quest", "Adventure", new BigDecimal("10.00"), "Explore galaxies"));
        repository.save(new Game(null, "Chess Master", "Puzzle", new BigDecimal("5.00"), "Classic board"));

        var result = repository.searchFullText("galaxies");

        assertThat(result).extracting(Game::getTitle).contains("Space Quest");
        assertThat(result).extracting(Game::getTitle).doesNotContain("Chess Master");
    }

    @Test
    void page_returnsRequestedSize() {
        for (int i=1;i<=25;i++) repository.save(new Game(null,"G"+i,"RPG", new BigDecimal("10.00"), "desc "+i));
        var page = repository.findAll(PageRequest.of(0,10));
        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
    }
}
