package br.com.volei.dao;

import br.com.volei.exception.PersistenciaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Fabrica de conexoes JDBC (SQLite) e inicializador automatico do schema SQL.
 */
public class ConnectionFactory {

    private static final String DEFAULT_URL = "jdbc:sqlite:volei.db";
    private final String jdbcUrl;

    public ConnectionFactory() {
        this(DEFAULT_URL);
    }

    public ConnectionFactory(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(jdbcUrl);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
            return conn;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao abrir conexao JDBC com o banco de dados.", e);
        }
    }

    /**
     * Executa o script sql/schema.sql para garantir que todas as tabelas existam.
     */
    public void inicializarBanco() {
        String sql = carregarSchemaSql();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String comando : sql.split(";")) {
                String limpo = removerComentarios(comando).trim();
                if (!limpo.isEmpty()) {
                    stmt.execute(limpo);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inicializar o schema do banco de dados.", e);
        }
    }

    private String carregarSchemaSql() {
        Path schemaPath = Path.of("sql", "schema.sql");
        if (Files.exists(schemaPath)) {
            try {
                return Files.readString(schemaPath);
            } catch (IOException e) {
                throw new PersistenciaException("Erro ao ler o arquivo sql/schema.sql.", e);
            }
        }
        return """
                PRAGMA foreign_keys = ON;
                CREATE TABLE IF NOT EXISTS membros (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tipo TEXT NOT NULL CHECK (tipo IN ('JOGADOR', 'TECNICO')),
                    nome TEXT NOT NULL,
                    idade INTEGER NOT NULL CHECK (idade >= 12 AND idade <= 90),
                    salario REAL NOT NULL CHECK (salario >= 0)
                );
                CREATE TABLE IF NOT EXISTS tecnicos (
                    membro_id INTEGER PRIMARY KEY,
                    licenca_cbv TEXT NOT NULL UNIQUE,
                    anos_experiencia INTEGER NOT NULL CHECK (anos_experiencia >= 0),
                    titulos_conquistados INTEGER NOT NULL DEFAULT 0 CHECK (titulos_conquistados >= 0),
                    FOREIGN KEY (membro_id) REFERENCES membros(id) ON DELETE CASCADE
                );
                CREATE TABLE IF NOT EXISTS equipes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL UNIQUE,
                    categoria TEXT NOT NULL,
                    tecnico_id INTEGER,
                    FOREIGN KEY (tecnico_id) REFERENCES tecnicos(membro_id) ON DELETE SET NULL
                );
                CREATE TABLE IF NOT EXISTS jogadores (
                    membro_id INTEGER PRIMARY KEY,
                    numero_camisa INTEGER NOT NULL CHECK (numero_camisa >= 1 AND numero_camisa <= 99),
                    altura_cm REAL NOT NULL CHECK (altura_cm >= 140.0 AND altura_cm <= 240.0),
                    posicao TEXT NOT NULL CHECK (posicao IN ('LEVANTADOR', 'OPOSTO', 'PONTEIRO', 'CENTRAL', 'LIBERO')),
                    pontos_carreira INTEGER NOT NULL DEFAULT 0 CHECK (pontos_carreira >= 0),
                    equipe_id INTEGER,
                    FOREIGN KEY (membro_id) REFERENCES membros(id) ON DELETE CASCADE,
                    FOREIGN KEY (equipe_id) REFERENCES equipes(id) ON DELETE SET NULL
                );
                """;
    }

    private String removerComentarios(String bloco) {
        StringBuilder sb = new StringBuilder();
        for (String linha : bloco.split("\n")) {
            String trimmed = linha.trim();
            if (!trimmed.startsWith("--")) {
                sb.append(linha).append('\n');
            }
        }
        return sb.toString();
    }
}
