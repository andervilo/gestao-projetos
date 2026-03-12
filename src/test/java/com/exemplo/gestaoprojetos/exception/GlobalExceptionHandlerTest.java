package com.exemplo.gestaoprojetos.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/test");
    }

    @Test
    @DisplayName("deve retornar 422 Unprocessable Entity para MethodArgumentNotValidException")
    void deveRetornarUnprocessableEntity() {
        
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "campoId", "Erro no campo falso");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        
        ResponseEntity<Object> response = exceptionHandler.handleValidationExceptions(ex, request);

        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("path")).isEqualTo("/api/test");
        assertThat(body.get("fieldErrors")).isNotNull();

        List<Map<String, String>> fieldErrors = (List<Map<String, String>>) body.get("fieldErrors");
        assertThat(fieldErrors).hasSize(1);
        assertThat(fieldErrors.get(0).get("field")).isEqualTo("campoId");
        assertThat(fieldErrors.get(0).get("message")).isEqualTo("Erro no campo falso");
    }

    @Test
    @DisplayName("deve retornar 404 Not Found para excecoes de nao encontrado")
    void deveRetornarNotFound() {
        
        ProjetoNaoEncontradoException ex = new ProjetoNaoEncontradoException();

        
        ResponseEntity<Object> response = exceptionHandler.handleNotFoundExceptions(ex, request);

        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("error")).isEqualTo("Not Found");
        assertThat(body.get("message")).isEqualTo(ex.getMessage());
    }

    @Test
    @DisplayName("deve retornar 400 Bad Request para validacoes de regra de negocio")
    void deveRetornarBadRequest() {
        
        TransicaoStatusInvalidaException ex = new TransicaoStatusInvalidaException("Transição proibida");

        
        ResponseEntity<Object> response = exceptionHandler.handleBadRequestExceptions(ex, request);

        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("error")).isEqualTo("Bad Request");
        assertThat(body.get("message")).isEqualTo("Transição proibida");
    }

    @Test
    @DisplayName("deve retornar 502 Bad Gateway para indisponibilidade de API externa")
    void deveRetornarBadGateway() {
        
        ServicoExternoIndisponivelException ex = new ServicoExternoIndisponivelException("API Fora");

        
        ResponseEntity<Object> response = exceptionHandler.handleBadGatewayExceptions(ex, request);

        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("error")).isEqualTo("Bad Gateway");
        assertThat(body.get("message")).isEqualTo("API Fora");
    }

    @Test
    @DisplayName("deve retornar 500 Internal Server Error para excecoes genericas")
    void deveRetornarInternalServerError() {
        
        Exception ex = new Exception("Erro fatal inesperado");

        
        ResponseEntity<Object> response = exceptionHandler.handleAllExceptions(ex, request);

        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("error")).isEqualTo("Internal Server Error");
        assertThat((String) body.get("message")).contains("Erro fatal inesperado");
    }
}
