package com.example.tictactoe.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.tictactoe.service.TicTacToeService;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/** Checks the controller's shape rather than its behaviour: mapped endpoints and return types. */
@WebMvcTest(TicTacToeController.class)
class TicTacToeControllerContractTest {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @MockitoBean
    private TicTacToeService gameService;

    private Map<RequestMappingInfo, HandlerMethod> ticTacToeControllerMethods() {
        Map<RequestMappingInfo, HandlerMethod> methods = new HashMap<>();
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            if (method.getBeanType() == TicTacToeController.class) {
                methods.put(info, method);
            }
        });
        return methods;
    }

    @Test
    void allRequiredEndpointsAreMapped() {
        Set<String> endpoints = new TreeSet<>();
        ticTacToeControllerMethods().keySet().forEach(info ->
                info.getMethodsCondition().getMethods().forEach(httpMethod ->
                        info.getPatternValues().forEach(path -> endpoints.add(httpMethod + " " + path))));

        assertEquals(new TreeSet<>(Set.of(
                "POST /games",
                "GET /games",
                "GET /games/{id}",
                "POST /games/{id}/move/{row}/{col}")), endpoints);
    }

    @Test
    void everyEndpointReturnsResponseEntity() {
        Map<RequestMappingInfo, HandlerMethod> methods = ticTacToeControllerMethods();
        assertFalse(methods.isEmpty(), "TicTacToeController has no mapped endpoints");

        methods.values().forEach(method -> assertTrue(
                ResponseEntity.class.isAssignableFrom(method.getMethod().getReturnType()),
                method.getMethod().getName() + " must return ResponseEntity but returns "
                        + method.getMethod().getReturnType().getSimpleName()));
    }
}
