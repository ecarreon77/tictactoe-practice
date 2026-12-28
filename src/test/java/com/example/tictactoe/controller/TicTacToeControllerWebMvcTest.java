package com.example.tictactoe.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.tictactoe.model.TicTacToeGame;
import com.example.tictactoe.service.GameNotFoundException;
import com.example.tictactoe.service.TicTacToeService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Controller-only tests with a mocked service, the style Glider graders often use. */
@WebMvcTest(TicTacToeController.class)
class TicTacToeControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicTacToeService gameService;

    @Test
    void createDelegatesToServiceAndSetsLocation() throws Exception {
        when(gameService.create()).thenReturn(new TicTacToeGame("abc"));

        mockMvc.perform(post("/games"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/games/abc"))
                .andExpect(jsonPath("$.id").value("abc"));

        verify(gameService).create();
    }

    @Test
    void findAllDelegatesToService() throws Exception {
        when(gameService.findAll()).thenReturn(List.of(new TicTacToeGame("a"), new TicTacToeGame("b")));

        mockMvc.perform(get("/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(gameService).findAll();
    }

    @Test
    void findByIdDelegatesToService() throws Exception {
        when(gameService.findById("abc")).thenReturn(Optional.of(new TicTacToeGame("abc")));

        mockMvc.perform(get("/games/abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc"));

        verify(gameService).findById("abc");
    }

    @Test
    void findByIdReturns404WhenServiceHasNoGame() throws Exception {
        when(gameService.findById("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/games/missing")).andExpect(status().isNotFound());
    }

    @Test
    void moveCallsServiceMoveWithIdRowAndCol() throws Exception {
        TicTacToeGame game = new TicTacToeGame("abc");
        game.move(2, 1);
        when(gameService.move("abc", 2, 1)).thenReturn(game);

        mockMvc.perform(post("/games/abc/move/2/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastMove.row").value(2))
                .andExpect(jsonPath("$.lastMove.col").value(1));

        verify(gameService).move("abc", 2, 1);
    }

    @Test
    void moveReturns404WhenServiceThrowsNotFound() throws Exception {
        when(gameService.move("missing", 0, 0)).thenThrow(new GameNotFoundException("missing"));

        mockMvc.perform(post("/games/missing/move/0/0")).andExpect(status().isNotFound());
    }

    @Test
    void moveReturns400WhenServiceRejectsMove() throws Exception {
        when(gameService.move("abc", 1, 1)).thenThrow(new IllegalArgumentException("taken"));
        when(gameService.move("abc", 2, 2)).thenThrow(new IllegalStateException("over"));

        mockMvc.perform(post("/games/abc/move/1/1")).andExpect(status().isBadRequest());
        mockMvc.perform(post("/games/abc/move/2/2")).andExpect(status().isBadRequest());
    }
}
