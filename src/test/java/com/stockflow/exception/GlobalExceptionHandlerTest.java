package com.stockflow.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.stockflow.dto.common.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

/**
 * Testes unitários do tratamento global de exceções. O cenário de
 * {@code MethodArgumentNotValidException} (erro de validação Bean Validation)
 * já é coberto via {@code ProdutoControllerTest} através do MockMvc.
 */
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/produtos/1");
    }

    @Test
    @DisplayName("ResourceNotFoundException deve resultar em 404")
    void resourceNotFoundDeveResultarEm404() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleNotFound(
                new ResourceNotFoundException("Produto não encontrado"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo("Produto não encontrado");
    }

    @Test
    @DisplayName("SkuDuplicadoException deve resultar em 409")
    void skuDuplicadoDeveResultarEm409() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleSkuDuplicado(
                new SkuDuplicadoException("SKU-001"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("UsuarioDuplicadoException deve resultar em 409")
    void usuarioDuplicadoDeveResultarEm409() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleUsuarioDuplicado(
                new UsuarioDuplicadoException("Username já existe"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("EstoqueInsuficienteException deve resultar em 422")
    void estoqueInsuficienteDeveResultarEm422() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleEstoqueInsuficiente(
                new EstoqueInsuficienteException("Parafuso", 10, 20), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("BusinessException deve resultar em 400")
    void businessExceptionDeveResultarEm400() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleBusiness(
                new BusinessException("Regra de negócio violada"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("AccessDeniedException deve resultar em 403")
    void accessDeniedDeveResultarEm403() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleAccessDenied(
                new AccessDeniedException("Acesso negado"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("BadCredentialsException deve resultar em 401")
    void badCredentialsDeveResultarEm401() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleBadCredentials(
                new BadCredentialsException("Credenciais inválidas"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Exceção genérica não mapeada deve resultar em 500")
    void excecaoGenericaDeveResultarEm500() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleGeneric(
                new RuntimeException("Falha inesperada"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().message()).contains("inesperado");
    }
}
