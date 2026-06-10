package com.example.integration.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Tratador global de excecoes do integration-service.
 *
 * <p>Captura excecoes lancadas pelos controllers e as converte em respostas HTTP
 * padronizadas (corpo JSON com {@code timestamp}, {@code status}, {@code error} e
 * {@code message}), evitando expor stack traces ao cliente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata erros de validacao/estado convertendo-os em uma resposta HTTP 400 (Bad Request).
     *
     * <p>Aplica-se as excecoes {@link IllegalArgumentException} (ex.: falha ao ler o CSV) e
     * {@link IllegalStateException} (ex.: perfil padrao nao encontrado) lancadas pelo fluxo
     * de importacao.
     *
     * @param ex excecao capturada
     * @return resposta {@code 400} com um corpo contendo timestamp, status, descricao do
     *         erro e a mensagem da excecao
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(RuntimeException ex) {
        Map<String, Object> m = new HashMap<>();
        m.put("timestamp", LocalDateTime.now().toString());
        m.put("status", HttpStatus.BAD_REQUEST.value());
        m.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        m.put("message", ex.getMessage());
        return ResponseEntity.badRequest().body(m);
    }
}
