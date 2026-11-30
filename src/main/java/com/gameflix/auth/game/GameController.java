package com.gameflix.auth.game;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService service;
    private final long adminUserId;

    public GameController(GameService service, @Value("${app.admin.user-id:0}") long adminUserId) {
        this.service = service;
        this.adminUserId = adminUserId;
    }

    @GetMapping
    public List<Game> all() { return service.getAllGames(); }

    @GetMapping("/{id}")
    public Game one(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Game add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody GameInput input) {
        requireAdmin(jwt);
        return service.addGame(input.title(), input.genre());
    }

    @PutMapping("/{id}")
    public Game update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                       @Valid @RequestBody GameInput input) {
        requireAdmin(jwt);
        return service.updateGame(id, input.title(), input.genre());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        requireAdmin(jwt);
        service.deleteGame(id);
    }

    private void requireAdmin(Jwt jwt) {
        if (adminUserId <= 0 || jwt == null || !Long.toString(adminUserId).equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required");
        }
    }

    public record GameInput(@NotBlank @Size(max = 120) String title,
                            @NotBlank @Size(max = 80) String genre) {}
}
