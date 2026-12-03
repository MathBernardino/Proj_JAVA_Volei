package br.com.volei.model;

import br.com.volei.exception.DadosInvalidosException;
import br.com.volei.model.enums.Posicao;

/**
 * Subclasse concreta de Membro que representa um jogador de volei.
 * Demonstra Heranca, Encapsulamento, uso de ENUM (Posicao) e Polimorfismo.
 */
public class Jogador extends Membro {

    private Integer numeroCamisa;
    private Double alturaCm;
    private final Posicao posicao;
    private Integer pontosCarreira;
    private Integer equipeId;

    public Jogador(String nome, Integer idade, Double salario,
                   Integer numeroCamisa, Double alturaCm, Posicao posicao) {
        this(null, nome, idade, salario, numeroCamisa, alturaCm, posicao, 0, null);
    }

    public Jogador(Integer id, String nome, Integer idade, Double salario,
                   Integer numeroCamisa, Double alturaCm, Posicao posicao,
                   Integer pontosCarreira, Integer equipeId) {
        super(id, nome, idade, salario);
        if (posicao == null) {
            throw new DadosInvalidosException("A posicao do jogador e obrigatoria.");
        }
        this.posicao = posicao;
        setNumeroCamisa(numeroCamisa);
        setAlturaCm(alturaCm);
        setPontosCarreira(pontosCarreira == null ? 0 : pontosCarreira);
        this.equipeId = equipeId;
    }

    public Integer getNumeroCamisa() {
        return numeroCamisa;
    }

    public final void setNumeroCamisa(Integer numeroCamisa) {
        if (numeroCamisa == null || numeroCamisa < 1 || numeroCamisa > 99) {
            throw new DadosInvalidosException("O numero da camisa deve estar entre 1 e 99.");
        }
        this.numeroCamisa = numeroCamisa;
    }

    public Double getAlturaCm() {
        return alturaCm;
    }

    public final void setAlturaCm(Double alturaCm) {
        if (alturaCm == null || alturaCm < 140.0 || alturaCm > 240.0) {
            throw new DadosInvalidosException("A altura deve estar entre 140.0 cm e 240.0 cm.");
        }
        this.alturaCm = alturaCm;
    }

    public Posicao getPosicao() {
        return posicao;
    }

    public Integer getPontosCarreira() {
        return pontosCarreira;
    }

    public final void setPontosCarreira(Integer pontosCarreira) {
        if (pontosCarreira == null || pontosCarreira < 0) {
            throw new DadosInvalidosException("Os pontos na carreira nao podem ser negativos.");
        }
        this.pontosCarreira = pontosCarreira;
    }

    public Integer getEquipeId() {
        return equipeId;
    }

    public void setEquipeId(Integer equipeId) {
        this.equipeId = equipeId;
    }

    /**
     * Incrementa a pontuacao de carreira do jogador.
     */
    public void registrarPontos(Integer pontos) {
        if (pontos == null || pontos <= 0) {
            throw new DadosInvalidosException("A quantidade de pontos a registrar deve ser positiva.");
        }
        this.pontosCarreira += pontos;
    }

    @Override
    public Boolean buscar(String query) {
        if (query == null || query.isBlank()) {
            return false;
        }
        String termo = query.trim();
        return contemTermo(getNome(), termo)
                || contemTermo(posicao.name(), termo)
                || contemTermo(posicao.getDescricao(), termo)
                || String.valueOf(numeroCamisa).equals(termo);
    }

    @Override
    public Double calcularBonus() {
        // Bonus de 5% do salario base + R$ 1,50 por ponto marcado na carreira
        return (getSalario() * 0.05) + (pontosCarreira * 1.50);
    }

    @Override
    public String exibirDetalhes() {
        return String.format(
                "[JOGADOR #%s] %s | Camisa %d | Posicao: %s | Altura: %.1f cm | Idade: %d | Pontos: %d | Salario: R$ %.2f | Bonus: R$ %.2f",
                getId() == null ? "-" : getId(),
                getNome(),
                numeroCamisa,
                posicao.getDescricao(),
                alturaCm,
                getIdade(),
                pontosCarreira,
                getSalario(),
                calcularBonus()
        );
    }

    @Override
    public String getTipo() {
        return "JOGADOR";
    }
}
