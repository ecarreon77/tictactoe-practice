package com.example.tictactoe.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A 3x3 tic-tac-toe game. X always moves first. Serialised to JSON as {"id", "board", "nextPlayer",
 * "lastMove", "status", "winner", "winningLine"}.
 */
public class TicTacToeGame {

    private static final int SIZE = 3;

    private final String id;
    private final Player[][] cells = new Player[SIZE][SIZE];
    private Player nextPlayer = Player.X;
    private Move lastMove;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private Player winner;
    private List<List<Integer>> winningLine;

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
        // Validate game status
        if (status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Game is already over");
        }

        // Validate board boundaries
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException("Invalid board position");
        }

        // Validate cell availability
        if (cells[row][col] != null) {
            throw new IllegalArgumentException("Cell is already occupied");
        }

        Player currentPlayer = nextPlayer;

        // Place player's mark
        cells[row][col] = currentPlayer;

        // Check whether this move wins
        winningLine = findWinningLine(row, col, currentPlayer);

        boolean winningMove = winningLine != null;

        lastMove = new Move(currentPlayer, row, col, winningMove);

        if (winningMove) {
            winner = currentPlayer;

            status = currentPlayer == Player.X
                    ? GameStatus.X_WON
                    : GameStatus.O_WON;

            nextPlayer = null;
        } else if (isBoardFull()) {
            status = GameStatus.DRAW;
            nextPlayer = null;
        } else {
            nextPlayer = currentPlayer == Player.X
                    ? Player.O
                    : Player.X;
        }
    }

    private List<List<Integer>> findWinningLine(
            int row, int col, Player player) {

        // Check horizontal row
        boolean rowWin = true;

        for (int c = 0; c < SIZE; c++) {
            if (cells[row][c] != player) {
                rowWin = false;
                break;
            }
        }

        if (rowWin) {
            return Arrays.asList(
                    Arrays.asList(row, 0),
                    Arrays.asList(row, 1),
                    Arrays.asList(row, 2)
            );
        }

        // Check vertical column
        boolean colWin = true;

        for (int r = 0; r < SIZE; r++) {
            if (cells[r][col] != player) {
                colWin = false;
                break;
            }
        }

        if (colWin) {
            return Arrays.asList(
                    Arrays.asList(0, col),
                    Arrays.asList(1, col),
                    Arrays.asList(2, col)
            );
        }

        // Check main diagonal
        if (row == col) {

            boolean diagonalWin = true;

            for (int i = 0; i < SIZE; i++) {
                if (cells[i][i] != player) {
                    diagonalWin = false;
                    break;
                }
            }

            if (diagonalWin) {
                return Arrays.asList(
                        Arrays.asList(0, 0),
                        Arrays.asList(1, 1),
                        Arrays.asList(2, 2)
                );
            }
        }

        // Check anti-diagonal
        if (row + col == SIZE - 1) {

            boolean antiDiagonalWin = true;

            for (int i = 0; i < SIZE; i++) {
                if (cells[i][SIZE - 1 - i] != player) {
                    antiDiagonalWin = false;
                    break;
                }
            }

            if (antiDiagonalWin) {
                return Arrays.asList(
                        Arrays.asList(0, 2),
                        Arrays.asList(1, 1),
                        Arrays.asList(2, 0)
                );
            }
        }

        return null;
    }

    private boolean isBoardFull() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (cells[r][c] == null) {
                    return false;
                }
            }
        }

        return true;
    }

    public String getId() {
        return id;
    }

    /** One string per row, "." for an empty cell, e.g. ["X.O", ".X.", "O.."]. */
    public List<String> getBoard() {
        // TODO
        List<String> board = new ArrayList<>();

        for (int r = 0; r < SIZE; r++) {

            StringBuilder row = new StringBuilder();

            for (int c = 0; c < SIZE; c++) {

                row.append(
                        cells[r][c] == null
                                ? "."
                                : cells[r][c].name()
                );
            }

            board.add(row.toString());
        }

        return board;
    }

    /** Whose turn it is, or null once the game is over. */
    public Player getNextPlayer() {
        // TODO
        return nextPlayer;
    }

    /** The most recent move, or null before the first move. */
    public Move getLastMove() {
        // TODO
        return lastMove;
    }

    public GameStatus getStatus() {
        // TODO
        return status;
    }

    /** The winning player, or null while in progress or after a draw. */
    public Player getWinner() {
        // TODO
        return winner;
    }

    /** Stretch: the three [row, col] cells of the winning line, or null if nobody has won. */
    public List<List<Integer>> getWinningLine() {
        // TODO (stretch). Returns null until implemented so the JSON still serialises.
        return winningLine;
    }
}
