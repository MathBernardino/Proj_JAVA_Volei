package br.com.volei.cli;

import br.com.volei.dao.EquipeDAO;
import br.com.volei.dao.MembroDAO;
import br.com.volei.exception.VoleiException;
import br.com.volei.model.Equipe;
import br.com.volei.model.Jogador;
import br.com.volei.model.Membro;
import br.com.volei.model.Tecnico;
import br.com.volei.model.enums.Posicao;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Interface de Linha de Comando (CLI) para operacoes de cadastro, listagem,
 * busca e gestao de equipes integradas ao banco de dados JDBC.
 */
public class MenuCLI {

    private final MembroDAO membroDAO;
    private final EquipeDAO equipeDAO;
    private final Scanner scanner;

    public MenuCLI(MembroDAO membroDAO, EquipeDAO equipeDAO, Scanner scanner) {
        this.membroDAO = membroDAO;
        this.equipeDAO = equipeDAO;
        this.scanner = scanner;
    }

    public void iniciar() {
        boolean executando = true;
        System.out.println("============================================================");
        System.out.println("         SISTEMA DE GESTAO DE CLUBE DE VOLEI (JDBC)         ");
        System.out.println("============================================================");

        while (executando) {
            exibirMenu();
            String opcao = lerTexto("Escolha uma opcao: ");
            System.out.println();

            try {
                switch (opcao) {
                    case "1" -> cadastrarJogador();
                    case "2" -> cadastrarTecnico();
                    case "3" -> listarTodosMembros();
                    case "4" -> buscarMembrosPorTermo();
                    case "5" -> buscarJogadoresPorPosicao();
                    case "6" -> cadastrarEquipe();
                    case "7" -> listarEquipes();
                    case "8" -> vincularMembroNaEquipe();
                    case "9" -> atualizarEstatisticas();
                    case "10" -> removerMembro();
                    case "0" -> {
                        executando = false;
                        System.out.println("Encerrando o sistema. Ate logo!");
                    }
                    default -> System.out.println("[AVISO] Opcao invalida. Tente novamente.");
                }
            } catch (VoleiException e) {
                System.out.println("[ERRO DE NEGOCIO] " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("[ERRO DE ENTRADA] Valor numerico invalido. Use apenas numeros (ex: 192.5).");
            } catch (Exception e) {
                System.out.println("[ERRO INESPERADO] " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void exibirMenu() {
        System.out.println("------------------------------------------------------------");
        System.out.println(" 1. Cadastrar Jogador");
        System.out.println(" 2. Cadastrar Tecnico (subclasse com novos atributos)");
        System.out.println(" 3. Listar todos os Membros (Jogadores e Tecnicos)");
        System.out.println(" 4. Buscar Membros (nome, posicao, camisa ou licenca CBV)");
        System.out.println(" 5. Buscar Jogadores por Posicao (ENUM)");
        System.out.println(" 6. Cadastrar Equipe");
        System.out.println(" 7. Listar Equipes e Elencos");
        System.out.println(" 8. Escalar Jogador / Definir Tecnico em Equipe");
        System.out.println(" 9. Registrar Pontos (Jogador) ou Titulo (Tecnico)");
        System.out.println("10. Remover Membro");
        System.out.println(" 0. Sair");
        System.out.println("------------------------------------------------------------");
    }

    private void cadastrarJogador() {
        System.out.println("--- Cadastro de Jogador ---");
        String nome = lerTexto("Nome: ");
        int idade = lerInteiro("Idade (12 a 90): ");
        double salario = lerDouble("Salario (R$): ");
        int numeroCamisa = lerInteiro("Numero da camisa (1 a 99): ");
        double alturaCm = lerDouble("Altura em cm (ex: 194.5): ");
        System.out.println("Posicoes disponiveis: " + Arrays.toString(Posicao.values()));
        Posicao posicao = Posicao.fromTexto(lerTexto("Posicao: "));

        Jogador jogador = new Jogador(nome, idade, salario, numeroCamisa, alturaCm, posicao);
        membroDAO.salvar(jogador);
        System.out.println("[OK] Jogador cadastrado com sucesso!");
        System.out.println("     " + jogador.exibirDetalhes());
    }

    private void cadastrarTecnico() {
        System.out.println("--- Cadastro de Tecnico ---");
        String nome = lerTexto("Nome: ");
        int idade = lerInteiro("Idade (12 a 90): ");
        double salario = lerDouble("Salario (R$): ");
        String licencaCBV = lerTexto("Licenca CBV (ex: CBV-2026-01): ");
        int anosExperiencia = lerInteiro("Anos de experiencia: ");
        int titulos = lerInteiro("Titulos conquistados: ");

        Tecnico tecnico = new Tecnico(null, nome, idade, salario, licencaCBV, anosExperiencia, titulos);
        membroDAO.salvar(tecnico);
        System.out.println("[OK] Tecnico cadastrado com sucesso!");
        System.out.println("     " + tecnico.exibirDetalhes());
    }

    private void listarTodosMembros() {
        System.out.println("--- Lista de Membros Cadastrados ---");
        List<Membro> membros = membroDAO.listarTodos();
        if (membros.isEmpty()) {
            System.out.println("Nenhum membro cadastrado no banco.");
            return;
        }
        for (Membro membro : membros) {
            System.out.println(" - " + membro.exibirDetalhes());
        }
        System.out.println("Total de membros: " + membros.size());
    }

    private void buscarMembrosPorTermo() {
        System.out.println("--- Busca de Membros ---");
        String termo = lerTexto("Digite o termo de busca (nome, posicao, camisa ou licenca CBV): ");
        List<Membro> encontrados = membroDAO.buscarPorTermo(termo);
        if (encontrados.isEmpty()) {
            System.out.println("Nenhum membro encontrado para '" + termo + "'.");
            return;
        }
        System.out.println("Resultados encontrados (" + encontrados.size() + "):");
        for (Membro m : encontrados) {
            System.out.println(" - " + m.exibirDetalhes());
        }
    }

    private void buscarJogadoresPorPosicao() {
        System.out.println("--- Busca de Jogadores por Posicao ---");
        System.out.println("Posicoes disponiveis: " + Arrays.toString(Posicao.values()));
        Posicao posicao = Posicao.fromTexto(lerTexto("Informe a posicao: "));
        List<Jogador> jogadores = membroDAO.buscarJogadoresPorPosicao(posicao);
        if (jogadores.isEmpty()) {
            System.out.println("Nenhum jogador encontrado na posicao " + posicao.getDescricao() + ".");
            return;
        }
        System.out.println("Jogadores na posicao " + posicao.getDescricao() + " (" + jogadores.size() + "):");
        for (Jogador j : jogadores) {
            System.out.println(" - " + j.exibirDetalhes());
        }
    }

    private void cadastrarEquipe() {
        System.out.println("--- Cadastro de Equipe ---");
        String nome = lerTexto("Nome da equipe: ");
        String categoria = lerTexto("Categoria (ex: Adulto Masculino, Sub-21 Feminino): ");
        Equipe equipe = new Equipe(nome, categoria);
        equipeDAO.salvar(equipe);
        System.out.println("[OK] Equipe cadastrada com sucesso! ID #" + equipe.getId());
    }

    private void listarEquipes() {
        System.out.println("--- Lista de Equipes ---");
        List<Equipe> equipes = equipeDAO.listarTodas();
        if (equipes.isEmpty()) {
            System.out.println("Nenhuma equipe cadastrada.");
            return;
        }
        for (Equipe equipe : equipes) {
            System.out.println(equipe);
            if (equipe.getJogadores().isEmpty()) {
                System.out.println("   (Sem jogadores escalados)");
            } else {
                for (Jogador j : equipe.getJogadores()) {
                    System.out.println("   * " + j.exibirDetalhes());
                }
            }
        }
    }

    private void vincularMembroNaEquipe() {
        System.out.println("--- Vincular Membro a Equipe ---");
        System.out.println("1. Escalar Jogador na Equipe");
        System.out.println("2. Definir Tecnico da Equipe");
        String tipo = lerTexto("Escolha (1 ou 2): ");

        int equipeId = lerInteiro("ID da Equipe: ");
        int membroId = lerInteiro("ID do Membro: ");

        if ("1".equals(tipo)) {
            equipeDAO.vincularJogador(equipeId, membroId);
            System.out.println("[OK] Jogador #" + membroId + " escalado na equipe #" + equipeId + ".");
        } else if ("2".equals(tipo)) {
            equipeDAO.definirTecnico(equipeId, membroId);
            System.out.println("[OK] Tecnico #" + membroId + " definido como comandante da equipe #" + equipeId + ".");
        } else {
            System.out.println("[AVISO] Opcao invalida.");
        }
    }

    private void atualizarEstatisticas() {
        System.out.println("--- Atualizar Estatisticas ---");
        System.out.println("1. Registrar Pontos para Jogador");
        System.out.println("2. Registrar Novo Titulo para Tecnico");
        String tipo = lerTexto("Escolha (1 ou 2): ");
        int membroId = lerInteiro("ID do Membro: ");

        if ("1".equals(tipo)) {
            int pontos = lerInteiro("Quantidade de pontos marcados: ");
            membroDAO.registrarPontosJogador(membroId, pontos);
            System.out.println("[OK] Pontos registrados com sucesso!");
        } else if ("2".equals(tipo)) {
            membroDAO.registrarTituloTecnico(membroId);
            System.out.println("[OK] Novo titulo registrado para o tecnico #" + membroId + "!");
        } else {
            System.out.println("[AVISO] Opcao invalida.");
        }
    }

    private void removerMembro() {
        System.out.println("--- Remover Membro ---");
        int id = lerInteiro("ID do membro a remover: ");
        membroDAO.remover(id);
        System.out.println("[OK] Membro #" + id + " removido com sucesso.");
    }

    private String lerTexto(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int lerInteiro(String prompt) {
        return Integer.parseInt(lerTexto(prompt));
    }

    private double lerDouble(String prompt) {
        return Double.parseDouble(lerTexto(prompt).replace(",", "."));
    }
}
