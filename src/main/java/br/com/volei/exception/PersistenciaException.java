package br.com.volei.exception;

/**
 * Lancada quando ocorre um erro na camada de persistencia JDBC.
 */
public class PersistenciaException extends VoleiException {

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }

    public PersistenciaException(String message) {
        super(message);
    }
}
