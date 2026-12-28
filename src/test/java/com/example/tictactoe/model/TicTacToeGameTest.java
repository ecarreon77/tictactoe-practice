package com.example.tictactoe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TicTacToeGameTest {

    private final TicTacToeGame game = new TicTacToeGame("g1");

    /** Plays moves given as row, col pairs, alternating X and O. */
    private void play(int... rowCols) {
        for (int i = 0; i < rowCols.length; i += 2) {
            game.move(rowCols[i], rowCols[i + 1]);
        }
    }

    @Test
    void newGameIsEmptyAndXMovesFirst() {
        assertEquals(List.of("...", "...", "..."), game.getBoard());
        assertEquals(Player.X, game.getNextPlayer());
        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
        assertNull(game.getLastMove());
        assertNull(game.getWinner());
    }

    @Test
    void playersAlternate() {
        play(1, 1);
        assertEquals(Player.O, game.getNextPlayer());
        play(0, 0);
        assertEquals(Player.X, game.getNextPlayer());
        assertEquals(List.of("O..", ".X.", "..."), game.getBoard());
    }

    @Test
    void lastMoveRecordsPlayerCellAndNonWinningMove() {
        play(1, 1, 0, 2);
        assertEquals(new Move(Player.O, 0, 2, false), game.getLastMove());
    }

    @Test
    void rowWin() {
        play(0, 0, 1, 0, 0, 1, 1, 1, 0, 2);
        assertEquals(new Move(Player.X, 0, 2, true), game.getLastMove());
        assertEquals(GameStatus.X_WON, game.getStatus());
        assertEquals(Player.X, game.getWinner());
    }

    @Test
    void columnWin() {
        play(0, 0, 0, 1, 2, 2, 1, 1, 0, 2, 2, 1);
        assertTrue(game.getLastMove().winningMove());
        assertEquals(GameStatus.O_WON, game.getStatus());
        assertEquals(Player.O, game.getWinner());
    }

    @Test
    void diagonalWin() {
        play(0, 0, 0, 1, 1, 1, 0, 2, 2, 2);
        assertTrue(game.getLastMove().winningMove());
        assertEquals(GameStatus.X_WON, game.getStatus());
    }

    @Test
    void antiDiagonalWin() {
        play(0, 0, 0, 2, 0, 1, 1, 1, 1, 2, 2, 0);
        assertTrue(game.getLastMove().winningMove());
        assertEquals(GameStatus.O_WON, game.getStatus());
    }

    @Test
    void movesBeforeTheWinAreNotWinningMoves() {
        play(0, 0, 1, 0, 0, 1, 1, 1);
        assertFalse(game.getLastMove().winningMove());
        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
    }

    @Test
    void fullBoardWithNoLineIsADraw() {
        play(0, 0, 0, 1, 0, 2, 1, 1, 1, 0, 1, 2, 2, 1, 2, 0, 2, 2);
        assertEquals(List.of("XOX", "XOO", "OXX"), game.getBoard());
        assertEquals(GameStatus.DRAW, game.getStatus());
        assertFalse(game.getLastMove().winningMove());
        assertNull(game.getWinner());
        assertNull(game.getNextPlayer());
    }

    @Test
    void winOnTheLastSquareIsAWinNotADraw() {
        play(0, 0, 0, 1, 0, 2, 1, 0, 1, 1, 1, 2, 2, 1, 2, 0, 2, 2);
        assertTrue(game.getLastMove().winningMove());
        assertEquals(GameStatus.X_WON, game.getStatus());
    }

    @Test
    void noNextPlayerOnceWon() {
        play(0, 0, 1, 0, 0, 1, 1, 1, 0, 2);
        assertNull(game.getNextPlayer());
    }

    @Test
    @Tag("stretch")
    void rejectsCellOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> game.move(3, 0));
        assertThrows(IllegalArgumentException.class, () -> game.move(0, -1));
    }

    @Test
    @Tag("stretch")
    void rejectsTakenCell() {
        play(1, 1);
        assertThrows(IllegalArgumentException.class, () -> game.move(1, 1));
        assertEquals(Player.O, game.getNextPlayer());
    }

    @Test
    @Tag("stretch")
    void rejectsMoveAfterGameWon() {
        play(0, 0, 1, 0, 0, 1, 1, 1, 0, 2);
        assertThrows(IllegalStateException.class, () -> game.move(2, 2));
    }

    @Test
    @Tag("stretch")
    void winningLineForRow() {
        play(0, 0, 1, 0, 0, 1, 1, 1, 0, 2);
        assertEquals(List.of(List.of(0, 0), List.of(0, 1), List.of(0, 2)), game.getWinningLine());
    }

    @Test
    @Tag("stretch")
    void winningLineForAntiDiagonal() {
        play(0, 0, 0, 2, 0, 1, 1, 1, 1, 2, 2, 0);
        assertEquals(List.of(List.of(0, 2), List.of(1, 1), List.of(2, 0)), game.getWinningLine());
    }

    @Test
    @Tag("stretch")
    void noWinningLineWhileInProgress() {
        play(1, 1);
        assertNull(game.getWinningLine());
    }
}
