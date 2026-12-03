package br.com.volei.exception;

/**
 * Excecao base de negocio do sistema de gestao de volei.
 */
public class VoleiException extends RuntimeException {

    public VoleiException(String message) {
        super(message);
    }

    public VoleiException(String message, Throwable cause) {
        super(message, cause);
    }
}
