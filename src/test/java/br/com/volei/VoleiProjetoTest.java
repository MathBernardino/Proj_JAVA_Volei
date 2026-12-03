package br.com.volei;

import br.com.volei.dao.ConnectionFactory;
import br.com.volei.dao.EquipeDAO;
import br.com.volei.dao.MembroDAO;
import br.com.volei.exception.DadosInvalidosException;
import br.com.volei.exception.EntidadeNaoEncontradaException;
import br.com.volei.model.ClubeVolei;
import br.com.volei.model.Equipe;
import br.com.volei.model.Jogador;
import br.com.volei.model.Membro;
import br.com.volei.model.Tecnico;
import br.com.volei.model.enums.Posicao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VoleiProjetoTest {

    @TempDir
    Path tempDir;

    private MembroDAO membroDAO;
    private EquipeDAO equipeDAO;

    @BeforeEach
    void setUp() {
        String dbUrl = "jdbc:sqlite:" + tempDir.resolve("teste_volei.db").toAbsolutePath();
        ConnectionFactory cf = new ConnectionFactory(dbUrl);
        cf.inicializarBanco();
        membroDAO = new MembroDAO(cf);
        equipeDAO = new EquipeDAO(cf, membroDAO);
    }

    @Test
    void deveValidarEncapsulamentoEExcecoesPersonalizadas() {
        assertThrows(DadosInvalidosException.class,
                () -> new Jogador("", 22, 5000.0, 10, 195.0, Posicao.PONTEIRO));
        assertThrows(DadosInvalidosException.class,
                () -> new Jogador("Bruno", 25, 5000.0, 100, 190.0, Posicao.LEVANTADOR));
        assertThrows(DadosInvalidosException.class,
                () -> new Jogador("Lucarelli", 25, -100.0, 18, 196.0, Posicao.PONTEIRO));
        assertThrows(DadosInvalidosException.class,
                () -> new Tecnico("Bernardinho", 60, 20000.0, " ", 30));
        assertThrows(DadosInvalidosException.class,
                () -> Posicao.fromTexto("GOLEIRO"));
    }

    @Test
    void deveTestarComposicaoClubeVoleiEPolimorfismo() {
        ClubeVolei clube = new ClubeVolei("Volei Brasil Clube");
        Jogador j1 = new Jogador("Bruno Rezende", 35, 18000.0, 1, 190.0, Posicao.LEVANTADOR);
        Jogador j2 = new Jogador("Wallace", 34, 20000.0, 8, 198.0, Posicao.OPOSTO);
        Tecnico t1 = new Tecnico("Bernardinho", 64, 30000.0, "CBV-0001", 35);
        t1.registrarTitulo();

        clube.criarEquipe("Selecao Principal", "Adulto Masculino");
        clube.escalarJogadorNaEquipe(j1, "Selecao Principal");
        clube.escalarJogadorNaEquipe(j2, "Selecao Principal");
        clube.definirTecnicoDaEquipe(t1, "Selecao Principal");

        assertEquals(1, clube.getQuantidadeTecnicos());
        assertEquals(1, clube.buscarJogadorPorPosicao(Posicao.LEVANTADOR).size());
        assertEquals(1, clube.buscarMembro("CBV-0001").size());
        assertEquals(1, clube.buscarMembro("Wallace").size());

        Equipe equipe = clube.buscarEquipePorNome("Selecao Principal");
        assertEquals(194.0, equipe.calcularMediaAltura(), 0.01);
        assertEquals(68000.0, equipe.calcularFolhaSalarial(), 0.01);

        assertThrows(EntidadeNaoEncontradaException.class,
                () -> clube.buscarEquipePorNome("Equipe Inexistente"));
    }

    @Test
    void devePersistirListarEBuscarJogadorETecnicoNoBancoJDBC() {
        Jogador jogador = new Jogador("Gabi Guimaraes", 30, 25000.0, 10, 180.0, Posicao.PONTEIRO);
        Tecnico tecnico = new Tecnico(null, "Ze Roberto", 70, 35000.0, "CBV-1992", 32, 12);

        membroDAO.salvar(jogador);
        membroDAO.salvar(tecnico);

        assertNotNull(jogador.getId());
        assertNotNull(tecnico.getId());

        List<Membro> todos = membroDAO.listarTodos();
        assertEquals(2, todos.size());

        // Busca polimorfica por nome, posicao e licenca CBV
        assertEquals(1, membroDAO.buscarPorTermo("Gabi").size());
        assertEquals(1, membroDAO.buscarPorTermo("CBV-1992").size());
        assertEquals(1, membroDAO.buscarJogadoresPorPosicao(Posicao.PONTEIRO).size());

        // Atualizacao de estatisticas especificas das subclasses
        membroDAO.registrarPontosJogador(jogador.getId(), 25);
        membroDAO.registrarTituloTecnico(tecnico.getId());

        Jogador jogadorAtualizado = (Jogador) membroDAO.buscarPorId(jogador.getId());
        Tecnico tecnicoAtualizado = (Tecnico) membroDAO.buscarPorId(tecnico.getId());
        assertEquals(25, jogadorAtualizado.getPontosCarreira());
        assertEquals(13, tecnicoAtualizado.getTitulosConquistados());

        // Persistencia de Equipe (Composicao) e vinculo com Jogador e Tecnico
        Equipe equipe = equipeDAO.salvar(new Equipe("Time Feminino A", "Adulto Feminino"));
        equipeDAO.definirTecnico(equipe.getId(), tecnico.getId());
        equipeDAO.vincularJogador(equipe.getId(), jogador.getId());

        Equipe equipeCarregada = equipeDAO.buscarPorId(equipe.getId());
        assertNotNull(equipeCarregada.getTecnico());
        assertEquals("CBV-1992", equipeCarregada.getTecnico().getLicencaCBV());
        assertEquals(1, equipeCarregada.getJogadores().size());
        assertEquals(180.0, equipeCarregada.calcularMediaAltura(), 0.01);

        // Remocao
        membroDAO.remover(jogador.getId());
        assertEquals(1, membroDAO.listarTodos().size());
        assertThrows(EntidadeNaoEncontradaException.class, () -> membroDAO.buscarPorId(jogador.getId()));
    }
}
