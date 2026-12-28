package com.example.tictactoe.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.tictactoe.model.TicTacToeGame;
import java.util.List;
import org.junit.jupiter.api.Test;

class TicTacToeServiceTest {

    private final TicTacToeService service = new TicTacToeService();

    @Test
    void createGivesEachGameAUniqueId() {
        TicTacToeGame first = service.create();
        TicTacToeGame second = service.create();
        assertNotEquals(first.getId(), second.getId());
        assertEquals(2, service.findAll().size());
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertTrue(service.findById("nope").isEmpty());
    }

    @Test
    void moveUpdatesTheStoredGame() {
        TicTacToeGame game = service.create();
        TicTacToeGame updated = service.move(game.getId(), 1, 1);

        assertEquals(List.of("...", ".X.", "..."), updated.getBoard());
        assertEquals(List.of("...", ".X.", "..."), service.findById(game.getId()).orElseThrow().getBoard());
    }

    @Test
    void moveOnUnknownGameThrows() {
        assertThrows(GameNotFoundException.class, () -> service.move("nope", 0, 0));
    }
}
