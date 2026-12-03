package br.com.volei.model;

import br.com.volei.exception.DadosInvalidosException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa uma equipe de volei vinculada ao clube (Composicao com ClubeVolei).
 * Agrega Jogadores e um Tecnico responsavel.
 */
public class Equipe {

    private Integer id;
    private final String nome;
    private String categoria;
    private Tecnico tecnico;
    private final List<Jogador> jogadores;

    public Equipe(String nome, String categoria) {
        this(null, nome, categoria);
    }

    public Equipe(Integer id, String nome, String categoria) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome da equipe nao pode ser vazio.");
        }
        this.id = id;
        this.nome = nome.trim();
        setCategoria(categoria);
        this.jogadores = new ArrayList<>();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        if (id != null && id <= 0) {
            throw new DadosInvalidosException("O ID da equipe deve ser positivo.");
        }
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public final void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new DadosInvalidosException("A categoria da equipe nao pode ser vazia.");
        }
        this.categoria = categoria.trim();
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void definirTecnico(Tecnico tecnico) {
        if (tecnico == null) {
            throw new DadosInvalidosException("O tecnico nao pode ser nulo.");
        }
        this.tecnico = tecnico;
    }

    public List<Jogador> getJogadores() {
        return Collections.unmodifiableList(jogadores);
    }

    public void adicionarJogador(Jogador jogador) {
        if (jogador == null) {
            throw new DadosInvalidosException("O jogador nao pode ser nulo.");
        }
        boolean numeroRepetido = jogadores.stream()
                .anyMatch(j -> !j.equals(jogador) && j.getNumeroCamisa().equals(jogador.getNumeroCamisa()));
        if (numeroRepetido) {
            throw new DadosInvalidosException(
                    "Ja existe um jogador com a camisa " + jogador.getNumeroCamisa() + " na equipe " + nome + ".");
        }
        if (!jogadores.contains(jogador)) {
            jogadores.add(jogador);
        }
    }

    /**
     * Calcula a media de altura (em cm) dos jogadores escalados na equipe.
     */
    public Double calcularMediaAltura() {
        if (jogadores.isEmpty()) {
            return 0.0;
        }
        double soma = 0.0;
        for (Jogador jogador : jogadores) {
            soma += jogador.getAlturaCm();
        }
        return soma / jogadores.size();
    }

    /**
     * Calcula o total da folha salarial da equipe (jogadores + tecnico).
     */
    public Double calcularFolhaSalarial() {
        double total = tecnico != null ? tecnico.getSalario() : 0.0;
        for (Jogador jogador : jogadores) {
            total += jogador.getSalario();
        }
        return total;
    }

    @Override
    public String toString() {
        String nomeTecnico = (tecnico != null) ? tecnico.getNome() + " (" + tecnico.getLicencaCBV() + ")" : "Sem tecnico";
        return String.format(
                "Equipe #%s: %s [%s] | Tecnico: %s | Jogadores: %d | Media Altura: %.1f cm | Folha: R$ %.2f",
                id == null ? "-" : id,
                nome,
                categoria,
                nomeTecnico,
                jogadores.size(),
                calcularMediaAltura(),
                calcularFolhaSalarial()
        );
    }
}
