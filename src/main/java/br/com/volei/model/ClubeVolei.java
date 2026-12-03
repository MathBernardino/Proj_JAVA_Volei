package br.com.volei.model;

import br.com.volei.exception.DadosInvalidosException;
import br.com.volei.exception.EntidadeNaoEncontradaException;
import br.com.volei.model.enums.Posicao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe principal do dominio que representa o Clube de Volei.
 * Demonstra Composicao (possui Equipes que existem no contexto do clube)
 * e Agregacao (gerencia Membros de forma polimorfica).
 */
public class ClubeVolei {

    private final String nome;
    private final List<Membro> membros;
    private final List<Equipe> equipes;

    public ClubeVolei(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome do clube nao pode ser vazio.");
        }
        this.nome = nome.trim();
        this.membros = new ArrayList<>();
        this.equipes = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public List<Membro> getMembros() {
        return Collections.unmodifiableList(membros);
    }

    public List<Equipe> getEquipes() {
        return Collections.unmodifiableList(equipes);
    }

    public void adicionarMembro(Membro membro) {
        if (membro == null) {
            throw new DadosInvalidosException("O membro nao pode ser nulo.");
        }
        if (!membros.contains(membro)) {
            membros.add(membro);
        }
    }

    /**
     * Busca polimorfica em todos os membros cadastrados no clube.
     */
    public List<Membro> buscarMembro(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        List<Membro> resultados = new ArrayList<>();
        for (Membro membro : membros) {
            if (Boolean.TRUE.equals(membro.buscar(query))) {
                resultados.add(membro);
            }
        }
        return resultados;
    }

    /**
     * Filtra apenas Jogadores pela posicao informada (ENUM Posicao).
     */
    public List<Jogador> buscarJogadorPorPosicao(Posicao posicao) {
        if (posicao == null) {
            throw new DadosInvalidosException("A posicao de busca nao pode ser nula.");
        }
        List<Jogador> resultados = new ArrayList<>();
        for (Membro membro : membros) {
            if (membro instanceof Jogador jogador && jogador.getPosicao() == posicao) {
                resultados.add(jogador);
            }
        }
        return resultados;
    }

    public Integer getQuantidadeTecnicos() {
        int total = 0;
        for (Membro membro : membros) {
            if (membro instanceof Tecnico) {
                total++;
            }
        }
        return total;
    }

    /**
     * Cria uma nova Equipe como parte da composicao do ClubeVolei.
     */
    public Equipe criarEquipe(String nomeEquipe, String categoria) {
        boolean existe = equipes.stream()
                .anyMatch(e -> e.getNome().equalsIgnoreCase(nomeEquipe.trim()));
        if (existe) {
            throw new DadosInvalidosException("Ja existe uma equipe cadastrada com o nome '" + nomeEquipe + "'.");
        }
        Equipe equipe = new Equipe(nomeEquipe, categoria);
        equipes.add(equipe);
        return equipe;
    }

    public void escalarJogadorNaEquipe(Jogador jogador, String nomeEquipe) {
        Equipe equipe = buscarEquipePorNome(nomeEquipe);
        adicionarMembro(jogador);
        equipe.adicionarJogador(jogador);
    }

    public void definirTecnicoDaEquipe(Tecnico tecnico, String nomeEquipe) {
        Equipe equipe = buscarEquipePorNome(nomeEquipe);
        adicionarMembro(tecnico);
        equipe.definirTecnico(tecnico);
    }

    public Equipe buscarEquipePorNome(String nomeEquipe) {
        if (nomeEquipe == null || nomeEquipe.isBlank()) {
            throw new DadosInvalidosException("Informe o nome da equipe.");
        }
        return equipes.stream()
                .filter(e -> e.getNome().equalsIgnoreCase(nomeEquipe.trim()))
                .findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        "Equipe '" + nomeEquipe + "' nao encontrada no clube " + nome + "."));
    }
}
