package br.com.volei;

import br.com.volei.cli.MenuCLI;
import br.com.volei.dao.ConnectionFactory;
import br.com.volei.dao.EquipeDAO;
import br.com.volei.dao.MembroDAO;

import java.util.Scanner;

/**
 * Ponto de entrada da aplicacao de Gestao de Clube de Volei.
 */
public class Main {

    public static void main(String[] args) {
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.inicializarBanco();

        MembroDAO membroDAO = new MembroDAO(connectionFactory);
        EquipeDAO equipeDAO = new EquipeDAO(connectionFactory, membroDAO);

        try (Scanner scanner = new Scanner(System.in)) {
            MenuCLI menu = new MenuCLI(membroDAO, equipeDAO, scanner);
            menu.iniciar();
        }
    }
}
