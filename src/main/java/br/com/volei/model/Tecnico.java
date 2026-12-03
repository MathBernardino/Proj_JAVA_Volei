package br.com.volei.model;

import br.com.volei.exception.DadosInvalidosException;

/**
 * Subclasse concreta de Membro que representa um tecnico de volei.
 * Adiciona novos atributos especificos (licencaCBV, anosExperiencia, titulosConquistados)
 * totalmente integrados ao banco de dados JDBC e a interface CLI.
 */
public class Tecnico extends Membro {

    private final String licencaCBV;
    private Integer anosExperiencia;
    private Integer titulosConquistados;

    public Tecnico(String nome, Integer idade, Double salario,
                   String licencaCBV, Integer anosExperiencia) {
        this(null, nome, idade, salario, licencaCBV, anosExperiencia, 0);
    }

    public Tecnico(Integer id, String nome, Integer idade, Double salario,
                   String licencaCBV, Integer anosExperiencia, Integer titulosConquistados) {
        super(id, nome, idade, salario);
        if (licencaCBV == null || licencaCBV.isBlank()) {
            throw new DadosInvalidosException("A licenca CBV do tecnico e obrigatoria.");
        }
        this.licencaCBV = licencaCBV.trim().toUpperCase();
        setAnosExperiencia(anosExperiencia);
        setTitulosConquistados(titulosConquistados == null ? 0 : titulosConquistados);
    }

    public String getLicencaCBV() {
        return licencaCBV;
    }

    public Integer getAnosExperiencia() {
        return anosExperiencia;
    }

    public final void setAnosExperiencia(Integer anosExperiencia) {
        if (anosExperiencia == null || anosExperiencia < 0 || anosExperiencia > 70) {
            throw new DadosInvalidosException("Os anos de experiencia devem estar entre 0 e 70.");
        }
        this.anosExperiencia = anosExperiencia;
    }

    public Integer getTitulosConquistados() {
        return titulosConquistados;
    }

    public final void setTitulosConquistados(Integer titulosConquistados) {
        if (titulosConquistados == null || titulosConquistados < 0) {
            throw new DadosInvalidosException("A quantidade de titulos nao pode ser negativa.");
        }
        this.titulosConquistados = titulosConquistados;
    }

    /**
     * Registra um novo titulo conquistado pelo tecnico.
     */
    public void registrarTitulo() {
        this.titulosConquistados++;
    }

    @Override
    public Boolean buscar(String query) {
        if (query == null || query.isBlank()) {
            return false;
        }
        return contemTermo(getNome(), query)
                || contemTermo(licencaCBV, query)
                || contemTermo("TECNICO", query);
    }

    @Override
    public Double calcularBonus() {
        // Bonus de 10% do salario base + R$ 500,00 por titulo + R$ 100,00 por ano de experiencia
        return (getSalario() * 0.10) + (titulosConquistados * 500.0) + (anosExperiencia * 100.0);
    }

    @Override
    public String exibirDetalhes() {
        return String.format(
                "[TECNICO #%s] %s | Licenca CBV: %s | Exp.: %d anos | Titulos: %d | Idade: %d | Salario: R$ %.2f | Bonus: R$ %.2f",
                getId() == null ? "-" : getId(),
                getNome(),
                licencaCBV,
                anosExperiencia,
                titulosConquistados,
                getIdade(),
                getSalario(),
                calcularBonus()
        );
    }

    @Override
    public String getTipo() {
        return "TECNICO";
    }
}
