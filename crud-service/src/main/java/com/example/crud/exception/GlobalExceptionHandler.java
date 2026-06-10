package com.example.crud.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Tratador global de excecoes para os controladores REST do servico.
 *
 * <p>Converte excecoes de dominio e de validacao em respostas HTTP padronizadas
 * (com timestamp, status, erro e mensagem), garantindo um corpo de erro consistente
 * para os clientes da API.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Monta o corpo base de uma resposta de erro.
     *
     * @param status  o status HTTP da resposta
     * @param message a mensagem de erro a incluir
     * @return um mapa com os campos {@code timestamp}, {@code status}, {@code error} e {@code message}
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
     * Trata {@link NotFoundException}, retornando HTTP 404 (Not Found).
     *
     * @param ex a excecao capturada
     * @return resposta com status 404 e corpo de erro
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    /**
     * Trata {@link ConflictException}, retornando HTTP 409 (Conflict).
     *
     * @param ex a excecao capturada
     * @return resposta com status 409 e corpo de erro
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
    }

    /**
     * Trata falhas de validacao de Bean Validation ({@link MethodArgumentNotValidException}),
     * retornando HTTP 400 (Bad Request) com o detalhamento dos campos invalidos.
     *
     * @param ex a excecao de validacao capturada
     * @return resposta com status 400, corpo de erro e mapa {@code fields} com os erros por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, Object> b = body(HttpStatus.BAD_REQUEST, "Validacao falhou");
        Map<String, String> fields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> fields.put(fe.getField(), fe.getDefaultMessage()));
        b.put("fields", fields);
        return ResponseEntity.badRequest().body(b);
    }
}
