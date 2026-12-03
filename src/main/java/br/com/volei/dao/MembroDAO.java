package br.com.volei.dao;

import br.com.volei.exception.DadosInvalidosException;
import br.com.volei.exception.EntidadeNaoEncontradaException;
import br.com.volei.exception.PersistenciaException;
import br.com.volei.model.Jogador;
import br.com.volei.model.Membro;
import br.com.volei.model.Tecnico;
import br.com.volei.model.enums.Posicao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO JDBC responsavel pela persistencia polimorfica de Membro, Jogador e Tecnico.
 */
public class MembroDAO {

    private static final String SELECT_BASE = """
            SELECT m.id, m.tipo, m.nome, m.idade, m.salario,
                   j.numero_camisa, j.altura_cm, j.posicao, j.pontos_carreira, j.equipe_id,
                   t.licenca_cbv, t.anos_experiencia, t.titulos_conquistados
            FROM membros m
            LEFT JOIN jogadores j ON j.membro_id = m.id
            LEFT JOIN tecnicos t ON t.membro_id = m.id
            """;

    private final ConnectionFactory connectionFactory;

    public MembroDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    /**
     * Persiste um Membro (Jogador ou Tecnico) usando transacao JDBC em tabela base + tabela da subclasse.
     */
    public Membro salvar(Membro membro) {
        if (membro == null) {
            throw new DadosInvalidosException("Membro nao pode ser nulo.");
        }

        String sqlMembro = "INSERT INTO membros (tipo, nome, idade, salario) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idGerado;
                try (PreparedStatement ps = conn.prepareStatement(sqlMembro, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, membro.getTipo());
                    ps.setString(2, membro.getNome());
                    ps.setInt(3, membro.getIdade());
                    ps.setDouble(4, membro.getSalario());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new PersistenciaException("Nao foi possivel obter o ID gerado para o membro.");
                        }
                        idGerado = rs.getInt(1);
                    }
                }

                if (membro instanceof Jogador jogador) {
                    String sqlJogador = """
                            INSERT INTO jogadores (membro_id, numero_camisa, altura_cm, posicao, pontos_carreira, equipe_id)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sqlJogador)) {
                        ps.setInt(1, idGerado);
                        ps.setInt(2, jogador.getNumeroCamisa());
                        ps.setDouble(3, jogador.getAlturaCm());
                        ps.setString(4, jogador.getPosicao().name());
                        ps.setInt(5, jogador.getPontosCarreira());
                        if (jogador.getEquipeId() != null) {
                            ps.setInt(6, jogador.getEquipeId());
                        } else {
                            ps.setNull(6, Types.INTEGER);
                        }
                        ps.executeUpdate();
                    }
                } else if (membro instanceof Tecnico tecnico) {
                    String sqlTecnico = """
                            INSERT INTO tecnicos (membro_id, licenca_cbv, anos_experiencia, titulos_conquistados)
                            VALUES (?, ?, ?, ?)
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sqlTecnico)) {
                        ps.setInt(1, idGerado);
                        ps.setString(2, tecnico.getLicencaCBV());
                        ps.setInt(3, tecnico.getAnosExperiencia());
                        ps.setInt(4, tecnico.getTitulosConquistados());
                        ps.executeUpdate();
                    }
                } else {
                    throw new DadosInvalidosException("Subclasse de Membro nao suportada: " + membro.getClass().getSimpleName());
                }

                conn.commit();
                membro.setId(idGerado);
                return membro;
            } catch (SQLException e) {
                conn.rollback();
                if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                    throw new DadosInvalidosException("Registro duplicado: verifique se a licenca CBV ja esta cadastrada.");
                }
                throw new PersistenciaException("Erro ao salvar membro no banco de dados.", e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro de conexao ao salvar membro.", e);
        }
    }

    public List<Membro> listarTodos() {
        String sql = SELECT_BASE + " ORDER BY m.id ASC";
        List<Membro> membros = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                membros.add(mapearMembro(rs));
            }
            return membros;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar membros.", e);
        }
    }

    public List<Jogador> listarJogadores() {
        String sql = SELECT_BASE + " WHERE m.tipo = 'JOGADOR' ORDER BY m.nome ASC";
        List<Jogador> jogadores = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jogadores.add((Jogador) mapearMembro(rs));
            }
            return jogadores;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar jogadores.", e);
        }
    }

    public List<Tecnico> listarTecnicos() {
        String sql = SELECT_BASE + " WHERE m.tipo = 'TECNICO' ORDER BY m.nome ASC";
        List<Tecnico> tecnicos = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tecnicos.add((Tecnico) mapearMembro(rs));
            }
            return tecnicos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar tecnicos.", e);
        }
    }

    public Membro buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE m.id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearMembro(rs);
                }
                throw new EntidadeNaoEncontradaException("Membro com ID " + id + " nao encontrado.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar membro por ID.", e);
        }
    }

    /**
     * Busca membros usando o metodo polimorfico buscar(query) sobre os registros persistidos.
     */
    public List<Membro> buscarPorTermo(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        List<Membro> encontrados = new ArrayList<>();
        for (Membro membro : listarTodos()) {
            if (Boolean.TRUE.equals(membro.buscar(query))) {
                encontrados.add(membro);
            }
        }
        return encontrados;
    }

    public List<Jogador> buscarJogadoresPorPosicao(Posicao posicao) {
        if (posicao == null) {
            throw new DadosInvalidosException("A posicao de busca e obrigatoria.");
        }
        String sql = SELECT_BASE + " WHERE m.tipo = 'JOGADOR' AND j.posicao = ? ORDER BY m.nome ASC";
        List<Jogador> jogadores = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, posicao.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jogadores.add((Jogador) mapearMembro(rs));
                }
            }
            return jogadores;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar jogadores por posicao.", e);
        }
    }

    public void registrarPontosJogador(int membroId, int pontos) {
        Membro membro = buscarPorId(membroId);
        if (!(membro instanceof Jogador jogador)) {
            throw new DadosInvalidosException("O membro #" + membroId + " nao e um Jogador.");
        }
        jogador.registrarPontos(pontos);

        String sql = "UPDATE jogadores SET pontos_carreira = ? WHERE membro_id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogador.getPontosCarreira());
            ps.setInt(2, membroId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar pontos do jogador.", e);
        }
    }

    public void registrarTituloTecnico(int membroId) {
        Membro membro = buscarPorId(membroId);
        if (!(membro instanceof Tecnico tecnico)) {
            throw new DadosInvalidosException("O membro #" + membroId + " nao e um Tecnico.");
        }
        tecnico.registrarTitulo();

        String sql = "UPDATE tecnicos SET titulos_conquistados = ? WHERE membro_id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tecnico.getTitulosConquistados());
            ps.setInt(2, membroId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar titulos do tecnico.", e);
        }
    }

    public void remover(int id) {
        String sql = "DELETE FROM membros WHERE id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int linhas = ps.executeUpdate();
            if (linhas == 0) {
                throw new EntidadeNaoEncontradaException("Membro com ID " + id + " nao encontrado para remocao.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover membro.", e);
        }
    }

    private Membro mapearMembro(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String nome = rs.getString("nome");
        int idade = rs.getInt("idade");
        double salario = rs.getDouble("salario");

        if ("JOGADOR".equals(tipo)) {
            int numeroCamisa = rs.getInt("numero_camisa");
            double alturaCm = rs.getDouble("altura_cm");
            Posicao posicao = Posicao.valueOf(rs.getString("posicao"));
            int pontosCarreira = rs.getInt("pontos_carreira");
            int equipeIdRaw = rs.getInt("equipe_id");
            Integer equipeId = rs.wasNull() ? null : equipeIdRaw;
            return new Jogador(id, nome, idade, salario, numeroCamisa, alturaCm, posicao, pontosCarreira, equipeId);
        } else if ("TECNICO".equals(tipo)) {
            String licencaCBV = rs.getString("licenca_cbv");
            int anosExperiencia = rs.getInt("anos_experiencia");
            int titulos = rs.getInt("titulos_conquistados");
            return new Tecnico(id, nome, idade, salario, licencaCBV, anosExperiencia, titulos);
        }
        throw new PersistenciaException("Tipo de membro desconhecido no banco: " + tipo);
    }
}
