package com.gameflix.auth.game;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GameService {
    private final GameRepository repository;
    public GameService(GameRepository repository) { this.repository = repository; }

    public List<Game> getAllGames() { return repository.findAll(); }

    public Game findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
    }
    public Game addGame(String title, String genre) {
        return repository.save(new Game(title.trim(), genre.trim()));
    }
    public Game updateGame(Long id, String title, String genre) {
        Game game = findById(id);
        game.update(title.trim(), genre.trim());
        return repository.save(game);
    }
    public void deleteGame(Long id) { repository.delete(findById(id)); }
}
