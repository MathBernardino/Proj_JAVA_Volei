package br.com.volei.exception;

/**
 * Lancada quando um atributo viola as regras de validacao e encapsulamento do dominio.
 */
public class DadosInvalidosException extends VoleiException {

    public DadosInvalidosException(String message) {
        super(message);
    }
}
