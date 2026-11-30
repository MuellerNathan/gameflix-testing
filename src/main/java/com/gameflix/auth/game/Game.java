package com.gameflix.auth.game;

import jakarta.persistence.*;

@Entity
@Table(name = "games")
public class Game {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(nullable = false, length = 80)
    private String genre;

    protected Game() {}
    public Game(String title, String genre) {
        this.title = title;
        this.genre = genre;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public void update(String title, String genre) {
        this.title = title;
        this.genre = genre;
    }
}
