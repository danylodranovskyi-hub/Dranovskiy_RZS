package com.example.games.repository;

import com.example.games.AbstractIntegrationTest;
import com.example.games.domain.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class GameRepositoryIntegrationTest extends AbstractIntegrationTest {
    @Autowired GameJpaRepository repository;

    @BeforeEach
    void clean(){ repository.deleteAll(); }

    @Test
    void pagination_returnsPageMetadata() {
        for (int i=1;i<=25;i++) {
            repository.save(new Game(null,"G"+i,"RPG", new BigDecimal("10.00"), "d"));
        }
        var page = repository.findAll(PageRequest.of(0,10));
        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }
}
