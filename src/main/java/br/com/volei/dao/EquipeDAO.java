package br.com.volei.dao;

import br.com.volei.exception.DadosInvalidosException;
import br.com.volei.exception.EntidadeNaoEncontradaException;
import br.com.volei.exception.PersistenciaException;
import br.com.volei.model.Equipe;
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
 * DAO JDBC responsavel pela persistencia de Equipe e seus vinculos com Jogadores e Tecnico.
 */
public class EquipeDAO {

    private final ConnectionFactory connectionFactory;
    private final MembroDAO membroDAO;

    public EquipeDAO(ConnectionFactory connectionFactory, MembroDAO membroDAO) {
        this.connectionFactory = connectionFactory;
        this.membroDAO = membroDAO;
    }

    public Equipe salvar(Equipe equipe) {
        if (equipe == null) {
            throw new DadosInvalidosException("Equipe nao pode ser nula.");
        }
        String sql = "INSERT INTO equipes (nome, categoria, tecnico_id) VALUES (?, ?, ?)";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipe.getNome());
            ps.setString(2, equipe.getCategoria());
            if (equipe.getTecnico() != null && equipe.getTecnico().getId() != null) {
                ps.setInt(3, equipe.getTecnico().getId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    equipe.setId(rs.getInt(1));
                }
            }
            return equipe;
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                throw new DadosInvalidosException("Ja existe uma equipe cadastrada com o nome '" + equipe.getNome() + "'.");
            }
            throw new PersistenciaException("Erro ao salvar equipe no banco.", e);
        }
    }

    public List<Equipe> listarTodas() {
        String sql = "SELECT id, nome, categoria, tecnico_id FROM equipes ORDER BY id ASC";
        List<Equipe> equipes = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equipes.add(montarEquipeCompleta(conn, rs));
            }
            return equipes;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar equipes.", e);
        }
    }

    public Equipe buscarPorId(int id) {
        String sql = "SELECT id, nome, categoria, tecnico_id FROM equipes WHERE id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarEquipeCompleta(conn, rs);
                }
                throw new EntidadeNaoEncontradaException("Equipe com ID " + id + " nao encontrada.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar equipe por ID.", e);
        }
    }

    public void vincularJogador(int equipeId, int jogadorId) {
        Equipe equipe = buscarPorId(equipeId);
        Membro membro = membroDAO.buscarPorId(jogadorId);
        if (!(membro instanceof Jogador jogador)) {
            throw new DadosInvalidosException("O membro #" + jogadorId + " nao e um Jogador.");
        }

        // Valida regras de dominio (como camisa duplicada na equipe)
        equipe.adicionarJogador(jogador);

        String sql = "UPDATE jogadores SET equipe_id = ? WHERE membro_id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipeId);
            ps.setInt(2, jogadorId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao vincular jogador a equipe.", e);
        }
    }

    public void definirTecnico(int equipeId, int tecnicoId) {
        buscarPorId(equipeId); // garante que a equipe existe
        Membro membro = membroDAO.buscarPorId(tecnicoId);
        if (!(membro instanceof Tecnico)) {
            throw new DadosInvalidosException("O membro #" + tecnicoId + " nao e um Tecnico.");
        }

        String sql = "UPDATE equipes SET tecnico_id = ? WHERE id = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tecnicoId);
            ps.setInt(2, equipeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao definir tecnico da equipe.", e);
        }
    }

    private Equipe montarEquipeCompleta(Connection conn, ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String categoria = rs.getString("categoria");
        int tecnicoIdRaw = rs.getInt("tecnico_id");
        boolean temTecnico = !rs.wasNull();

        Equipe equipe = new Equipe(id, nome, categoria);

        if (temTecnico) {
            Membro m = membroDAO.buscarPorId(tecnicoIdRaw);
            if (m instanceof Tecnico tecnico) {
                equipe.definirTecnico(tecnico);
            }
        }

        String sqlJogadores = """
                SELECT m.id, m.nome, m.idade, m.salario,
                       j.numero_camisa, j.altura_cm, j.posicao, j.pontos_carreira, j.equipe_id
                FROM membros m
                INNER JOIN jogadores j ON j.membro_id = m.id
                WHERE j.equipe_id = ?
                ORDER BY j.numero_camisa ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sqlJogadores)) {
            ps.setInt(1, id);
            try (ResultSet rsJog = ps.executeQuery()) {
                while (rsJog.next()) {
                    Jogador jogador = new Jogador(
                            rsJog.getInt("id"),
                            rsJog.getString("nome"),
                            rsJog.getInt("idade"),
                            rsJog.getDouble("salario"),
                            rsJog.getInt("numero_camisa"),
                            rsJog.getDouble("altura_cm"),
                            Posicao.valueOf(rsJog.getString("posicao")),
                            rsJog.getInt("pontos_carreira"),
                            rsJog.getInt("equipe_id")
                    );
                    equipe.adicionarJogador(jogador);
                }
            }
        }
        return equipe;
    }
}
