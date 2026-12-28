package com.example.tictactoe.service;

import com.example.tictactoe.model.TicTacToeGame;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class TicTacToeService {

    /** Creates and stores a new game with a unique id. */
    public TicTacToeGame create() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<TicTacToeGame> findAll() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    public Optional<TicTacToeGame> findById(String id) {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Plays the next player's mark at row, col.
     *
     * @throws GameNotFoundException if no game has this id
     */
    public TicTacToeGame move(String id, int row, int col) {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }
}
