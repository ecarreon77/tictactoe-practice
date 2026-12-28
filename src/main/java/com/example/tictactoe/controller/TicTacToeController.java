package com.example.tictactoe.controller;

import com.example.tictactoe.model.TicTacToeGame;
import com.example.tictactoe.service.GameNotFoundException;
import com.example.tictactoe.service.TicTacToeService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/games")
public class TicTacToeController {

    private final TicTacToeService gameService;

    public TicTacToeController(TicTacToeService gameService) {
        this.gameService = gameService;
    }

    /** Calls gameService.create(). 201 Created, Location: /games/{id}, body = new game. */
    @PostMapping
    public ResponseEntity<TicTacToeGame> create() {
        // TODO
        TicTacToeGame game = gameService.create();

        return ResponseEntity
                .created(java.net.URI.create("/games/" + game.getId()))
                .body(game);
    }

    /** Calls gameService.findAll(). 200 OK with all games. */
    @GetMapping
    public ResponseEntity<List<TicTacToeGame>> findAll() {
        // TODO
        return ResponseEntity.ok(gameService.findAll());
    }

    /** Calls gameService.findById(id). 200 OK with the game, or 404 Not Found. */
    @GetMapping("/{id}")
    public ResponseEntity<TicTacToeGame> findById(@PathVariable String id) {
        // TODO
        return gameService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Calls gameService.move(id, row, col). 200 OK with the updated game, 404 Not Found if no such
     * game, 400 Bad Request if the move is invalid.
     */
    @PostMapping("/{id}/move/{row}/{col}")
    public ResponseEntity<TicTacToeGame> move(@PathVariable String id, @PathVariable int row, @PathVariable int col) {
        // TODO
        try {
            TicTacToeGame game = gameService.move(id, row, col);

            return ResponseEntity.ok(game);

        } catch (GameNotFoundException e) {

            return ResponseEntity.notFound().build();

        } catch (IllegalArgumentException | IllegalStateException e) {

            return ResponseEntity.badRequest().build();
        }
    }
}
