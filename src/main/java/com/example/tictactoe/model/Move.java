package com.example.tictactoe.model;

/** A move that has been played, and whether it completed a line of three. */
public record Move(Player player, int row, int col, boolean winningMove) {
}
