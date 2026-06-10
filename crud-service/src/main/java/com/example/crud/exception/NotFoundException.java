package com.example.crud.exception;

/**
 * Excecao lancada quando um recurso solicitado (usuario, perfil ou token) nao e
 * encontrado.
 *
 * <p>Tratada pelo {@link GlobalExceptionHandler}, resultando em uma resposta HTTP
 * 404 (Not Found).</p>
 */
public class NotFoundException extends RuntimeException {
    /**
     * Cria a excecao com uma mensagem descritiva.
     *
     * @param message mensagem que descreve o recurso nao encontrado
     */
    public NotFoundException(String message) {
        super(message);
    }
}
