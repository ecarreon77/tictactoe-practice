package com.example.tictactoe.model;

import java.util.List;

/**
 * A 3x3 tic-tac-toe game. X always moves first. Serialised to JSON as {"id", "board", "nextPlayer",
 * "lastMove", "status", "winner", "winningLine"}.
 */
public class TicTacToeGame {

    private static final int SIZE = 3;

    private final String id;
    private final Player[][] cells = new Player[SIZE][SIZE];

    public TicTacToeGame(String id) {
        this.id = id;
    }

    /**
     * Places the next player's mark and records whether it was a winning move.
     *
     * Stretch: throw IllegalArgumentException if the cell is outside the board or already taken,
     * and IllegalStateException if the game is over.
     */
    public void move(int row, int col) {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    public String getId() {
        return id;
    }

    /** One string per row, "." for an empty cell, e.g. ["X.O", ".X.", "O.."]. */
    public List<String> getBoard() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Whose turn it is, or null once the game is over. */
    public Player getNextPlayer() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    /** The most recent move, or null before the first move. */
    public Move getLastMove() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    public GameStatus getStatus() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    /** The winning player, or null while in progress or after a draw. */
    public Player getWinner() {
        // TODO
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Stretch: the three [row, col] cells of the winning line, or null if nobody has won. */
    public List<List<Integer>> getWinningLine() {
        // TODO (stretch). Returns null until implemented so the JSON still serialises.
        return null;
    }
}
