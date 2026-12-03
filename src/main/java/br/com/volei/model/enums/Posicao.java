package br.com.volei.model.enums;

import br.com.volei.exception.DadosInvalidosException;

/**
 * Enumeracao que representa as posicoes oficiais do voleibol.
 */
public enum Posicao {
    LEVANTADOR("Levantador", "Responsavel pela distribuicao das jogadas de ataque"),
    OPOSTO("Oposto", "Principal atacante de forca pela saida de rede"),
    PONTEIRO("Ponteiro", "Ataca pelas pontas e participa da recepcao de saque"),
    CENTRAL("Central", "Especialista em bloqueio e ataques rapidos pelo meio"),
    LIBERO("Libero", "Especialista defensivo em recepcao e defesa de quadra");

    private final String descricao;
    private final String funcao;

    Posicao(String descricao, String funcao) {
        this.descricao = descricao;
        this.funcao = funcao;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getFuncao() {
        return funcao;
    }

    /**
     * Converte uma string (nome do enum ou descricao) para o enum Posicao correspondente.
     */
    public static Posicao fromTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new DadosInvalidosException("Posicao nao pode ser vazia.");
        }
        String normalizado = texto.trim().toUpperCase()
                .replace("Í", "I")
                .replace("í", "I");
        for (Posicao p : values()) {
            if (p.name().equals(normalizado) || p.descricao.toUpperCase().equals(normalizado)) {
                return p;
            }
        }
        throw new DadosInvalidosException(
                "Posicao invalida: '" + texto + "'. Valores aceitos: LEVANTADOR, OPOSTO, PONTEIRO, CENTRAL, LIBERO.");
    }
}
