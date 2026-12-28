package com.example.tictactoe.service;

import com.example.tictactoe.model.TicTacToeGame;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;

@Service
public class TicTacToeService {

    private final ConcurrentMap<String, TicTacToeGame> games =
            new ConcurrentHashMap<>();

    /** Creates and stores a new game with a unique id. */
    public TicTacToeGame create() {
        // TODO
        String id = UUID.randomUUID().toString();

        TicTacToeGame game = new TicTacToeGame(id);

        games.put(id, game);

        return game;
    }

    public List<TicTacToeGame> findAll() {
        // TODO
        return List.copyOf(games.values());
    }

    public Optional<TicTacToeGame> findById(String id) {
        // TODO
        return Optional.ofNullable(games.get(id));
    }

    /**
     * Plays the next player's mark at row, col.
     *
     * @throws GameNotFoundException if no game has this id
     */
    public TicTacToeGame move(String id, int row, int col) {
        // TODO
        TicTacToeGame game = games.get(id);

        if (game == null) {
            throw new GameNotFoundException(id);
        }

        game.move(row, col);

        return game;
    }
}
