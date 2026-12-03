package com.example.games.domain;

import java.math.BigDecimal;

public class Game {
    private Long id;
    private String title;
    private String genre;
    private BigDecimal price;
    private String description;

    public Game() {}

    public Game(Long id, String title, String genre, BigDecimal price, String description) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.price = price;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
