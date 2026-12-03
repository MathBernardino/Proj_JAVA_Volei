package br.com.volei.model;

import br.com.volei.exception.DadosInvalidosException;

import java.util.Objects;

/**
 * Classe abstrata que representa qualquer integrante do clube de volei.
 * Demonstra Abstracao, Encapsulamento, Construtores e base para Heranca.
 */
public abstract class Membro {

    private Integer id;
    private final String nome;
    private Integer idade;
    private Double salario;

    protected Membro(String nome, Integer idade, Double salario) {
        this(null, nome, idade, salario);
    }

    protected Membro(Integer id, String nome, Integer idade, Double salario) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome do membro nao pode ser vazio.");
        }
        this.id = id;
        this.nome = nome.trim();
        setIdade(idade);
        setSalario(salario);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        if (id != null && id <= 0) {
            throw new DadosInvalidosException("O ID do membro deve ser positivo.");
        }
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public Integer getIdade() {
        return idade;
    }

    public final void setIdade(Integer idade) {
        if (idade == null || idade < 12 || idade > 90) {
            throw new DadosInvalidosException("A idade deve estar entre 12 e 90 anos.");
        }
        this.idade = idade;
    }

    public Double getSalario() {
        return salario;
    }

    public final void setSalario(Double salario) {
        if (salario == null || salario < 0.0) {
            throw new DadosInvalidosException("O salario nao pode ser negativo.");
        }
        this.salario = salario;
    }

    /**
     * Verifica de forma polimorfica se o membro corresponde ao termo buscado.
     */
    public abstract Boolean buscar(String query);

    /**
     * Calcula o bonus salarial de acordo com as regras especificas de cada subclasse.
     */
    public abstract Double calcularBonus();

    /**
     * Retorna uma representacao detalhada do membro para exibicao na interface.
     */
    public abstract String exibirDetalhes();

    /**
     * Retorna o tipo discriminador usado na persistencia relacional.
     */
    public abstract String getTipo();

    protected boolean contemTermo(String texto, String query) {
        if (texto == null || query == null || query.isBlank()) {
            return false;
        }
        return texto.toLowerCase().contains(query.trim().toLowerCase());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Membro membro)) return false;
        if (id != null && membro.id != null) {
            return Objects.equals(id, membro.id);
        }
        return Objects.equals(nome.toLowerCase(), membro.nome.toLowerCase())
                && Objects.equals(getTipo(), membro.getTipo());
    }

    @Override
    public int hashCode() {
        return id != null ? Objects.hash(id) : Objects.hash(nome.toLowerCase(), getTipo());
    }

    @Override
    public String toString() {
        return exibirDetalhes();
    }
}
