package com.example.crud.exception;

/**
 * Excecao lancada quando uma operacao viola uma restricao de unicidade, como
 * tentar criar um perfil ou usuario com nome/login ja existente.
 *
 * <p>Tratada pelo {@link GlobalExceptionHandler}, resultando em uma resposta HTTP
 * 409 (Conflict).</p>
 */
public class ConflictException extends RuntimeException {
    /**
     * Cria a excecao com uma mensagem descritiva.
     *
     * @param message mensagem que descreve o conflito ocorrido
     */
    public ConflictException(String message) {
        super(message);
    }
}
