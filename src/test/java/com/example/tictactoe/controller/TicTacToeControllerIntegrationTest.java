package com.example.tictactoe.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** End-to-end tests through the real controller and service. */
@SpringBootTest
@AutoConfigureMockMvc
class TicTacToeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String createGame() throws Exception {
        return JsonPath.read(mockMvc.perform(post("/games")).andReturn().getResponse().getContentAsString(), "$.id");
    }

    private ResultActions move(String id, int row, int col) throws Exception {
        return mockMvc.perform(post("/games/{id}/move/{row}/{col}", id, row, col));
    }

    /** Plays moves given as row, col pairs, alternating X and O. */
    private void play(String id, int... rowCols) throws Exception {
        for (int i = 0; i < rowCols.length; i += 2) {
            move(id, rowCols[i], rowCols[i + 1]).andExpect(status().isOk());
        }
    }

    @Test
    void createReturns201WithLocationHeader() throws Exception {
        var response = mockMvc.perform(post("/games"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.board", contains("...", "...", "...")))
                .andExpect(jsonPath("$.nextPlayer").value("X"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andReturn().getResponse();

        String id = JsonPath.read(response.getContentAsString(), "$.id");
        assertEquals("/games/" + id, response.getHeader("Location"));
    }

    @Test
    void getAllGamesIncludesCreatedGames() throws Exception {
        String first = createGame();
        String second = createGame();

        mockMvc.perform(get("/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(first)))
                .andExpect(jsonPath("$[*].id", hasItem(second)));
    }

    @Test
    void getGameById() throws Exception {
        String id = createGame();

        mockMvc.perform(get("/games/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void getUnknownGameReturns404() throws Exception {
        mockMvc.perform(get("/games/{id}", "does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void moveReturnsUpdatedGameWithNonWinningMove() throws Exception {
        String id = createGame();

        move(id, 1, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.board", contains("...", ".X.", "...")))
                .andExpect(jsonPath("$.lastMove.player").value("X"))
                .andExpect(jsonPath("$.lastMove.row").value(1))
                .andExpect(jsonPath("$.lastMove.col").value(1))
                .andExpect(jsonPath("$.lastMove.winningMove").value(false))
                .andExpect(jsonPath("$.nextPlayer").value("O"));
    }

    @Test
    void moveOnUnknownGameReturns404() throws Exception {
        move("does-not-exist", 0, 0).andExpect(status().isNotFound());
    }

    @Test
    void winningMoveIsFlaggedAndEndsTheGame() throws Exception {
        String id = createGame();
        play(id, 0, 0, 1, 0, 0, 1, 1, 1);

        move(id, 0, 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.board", contains("XXX", "OO.", "...")))
                .andExpect(jsonPath("$.lastMove.winningMove").value(true))
                .andExpect(jsonPath("$.status").value("X_WON"))
                .andExpect(jsonPath("$.winner").value("X"))
                .andExpect(jsonPath("$.nextPlayer").doesNotExist());
    }

    @Test
    void oCanWinOnADiagonal() throws Exception {
        String id = createGame();
        play(id, 0, 0, 0, 2, 0, 1, 1, 1, 1, 2);

        move(id, 2, 0)
                .andExpect(jsonPath("$.lastMove.player").value("O"))
                .andExpect(jsonPath("$.lastMove.winningMove").value(true))
                .andExpect(jsonPath("$.status").value("O_WON"));
    }

    @Test
    void fullBoardWithNoWinnerIsADraw() throws Exception {
        String id = createGame();
        play(id, 0, 0, 0, 1, 0, 2, 1, 1, 1, 0, 1, 2, 2, 1, 2, 0);

        move(id, 2, 2)
                .andExpect(jsonPath("$.lastMove.winningMove").value(false))
                .andExpect(jsonPath("$.status").value("DRAW"))
                .andExpect(jsonPath("$.winner").doesNotExist());
    }

    @Test
    @Tag("stretch")
    void takenCellReturns400() throws Exception {
        String id = createGame();
        play(id, 1, 1);

        move(id, 1, 1).andExpect(status().isBadRequest());
    }

    @Test
    @Tag("stretch")
    void cellOutsideBoardReturns400() throws Exception {
        String id = createGame();

        move(id, 3, 0).andExpect(status().isBadRequest());
    }

    @Test
    @Tag("stretch")
    void moveAfterGameWonReturns400() throws Exception {
        String id = createGame();
        play(id, 0, 0, 1, 0, 0, 1, 1, 1, 0, 2);

        move(id, 2, 2).andExpect(status().isBadRequest());
    }

    @Test
    @Tag("stretch")
    void winningLineIsReturned() throws Exception {
        String id = createGame();
        play(id, 0, 0, 0, 1, 1, 1, 0, 2);

        move(id, 2, 2)
                .andExpect(jsonPath("$.winningLine[0]", contains(0, 0)))
                .andExpect(jsonPath("$.winningLine[1]", contains(1, 1)))
                .andExpect(jsonPath("$.winningLine[2]", contains(2, 2)));
    }
}
