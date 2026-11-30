package com.gameflix.auth.game;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {
    @Mock private GameRepository repository;
    @InjectMocks private GameService service;

    @Test
    void getAllGames_returnsCatalog() {
        Game game = new Game("RuneScape", "MMORPG");
        when(repository.findAll()).thenReturn(List.of(game));
        assertEquals(List.of(game), service.getAllGames());
    }

    @Test
    void findById_returnsExistingGame() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Game("RuneScape", "MMORPG")));
        assertEquals("RuneScape", service.findById(1L).getTitle());
    }

    @Test
    void findById_reportsNotFoundForMissingGame() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.findById(99L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}
