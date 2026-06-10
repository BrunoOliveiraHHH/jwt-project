package com.example.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Tratador global de excecoes dos controllers REST do servico de autenticacao.
 *
 * <p>Converte excecoes lancadas durante o fluxo de autenticacao em respostas
 * HTTP padronizadas (com timestamp, status, erro e mensagem), mapeando falhas
 * de credenciais para {@code 401 Unauthorized} e argumentos invalidos (ex.:
 * refresh token invalido/expirado) para {@code 400 Bad Request}.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Monta o corpo padronizado da resposta de erro.
     *
     * @param status  o status HTTP a reportar
     * @param message a mensagem descritiva do erro
     * @return um mapa com timestamp, status, descricao do erro e mensagem
     */
    private Map<String, Object> body(HttpStatus status, String message) {
        Map<String, Object> m = new HashMap<>();
        m.put("timestamp", LocalDateTime.now().toString());
        m.put("status", status.value());
        m.put("error", status.getReasonPhrase());
        m.put("message", message);
        return m;
    }

    /**
     * Trata falhas de autenticacao (credenciais invalidas, usuario inativo ou
     * inexistente), retornando {@code 401 Unauthorized}.
     *
     * @param ex a excecao de credenciais invalidas capturada
     * @return a resposta HTTP {@code 401} com o corpo de erro padronizado
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(body(HttpStatus.UNAUTHORIZED, ex.getMessage()));
    }

    /**
     * Trata argumentos invalidos (ex.: refresh token invalido, revogado ou
     * expirado), retornando {@code 400 Bad Request}.
     *
     * @param ex a excecao de argumento invalido capturada
     * @return a resposta HTTP {@code 400} com o corpo de erro padronizado
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }
}
