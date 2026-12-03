package br.com.volei.exception;

/**
 * Lancada quando uma entidade buscada (Membro, Equipe, etc.) nao e encontrada.
 */
public class EntidadeNaoEncontradaException extends VoleiException {

    public EntidadeNaoEncontradaException(String message) {
        super(message);
    }
}
