package unifaj.projetos.arquivo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import unifaj.projetos.excecao.RecursoNaoEncontradoException;
import unifaj.projetos.modelo.EstadoProjeto;
import unifaj.projetos.modelo.Projeto;

/** Questão 2 - testes de leitura e atualização do arquivo Projetos.csv. */
class ProjetoCsvServiceTest {

	private static final String CONTEUDO = """
			id,nome,gp,gf,dataInicio,estado
			1,Portal do Cliente,Ana Souza,Carlos Lima,2026-02-01,ATIVO
			2,App Mobile,Ana Souza,Marina Alves,2026-03-10,NAO_INICIADO
			3,Migração ERP,Bruno Costa,Carlos Lima,2026-01-15,ATIVO
			""";

	@TempDir
	Path tempDir;

	private Path csv;
	private ProjetoArquivoService servico;

	@BeforeEach
	void preparar() throws IOException {
		csv = tempDir.resolve("Projetos.csv");
		Files.writeString(csv, CONTEUDO, StandardCharsets.UTF_8);
		servico = new ProjetoArquivoService(csv);
	}

	@Test
	void leTodosOsProjetosDoArquivo() {
		List<Projeto> projetos = servico.lerTodos();

		assertEquals(3, projetos.size());
		assertEquals(1, projetos.get(0).getId());
		assertEquals("Portal do Cliente", projetos.get(0).getNome());
		assertEquals("Ana Souza", projetos.get(0).getGp().getNome());
		assertEquals("Carlos Lima", projetos.get(0).getGf().getNome());
		assertEquals("2026-02-01", projetos.get(0).getDataInicio().toString());
		assertEquals(EstadoProjeto.ATIVO, projetos.get(0).getEstado());
		assertEquals(EstadoProjeto.NAO_INICIADO, projetos.get(1).getEstado());
	}

	@Test
	void atualizaProjetoAtivoParaFinalizadoEGravaNoArquivo() throws IOException {
		Projeto atualizado = servico.atualizarEstado(1, EstadoProjeto.FINALIZADO);

		assertEquals(EstadoProjeto.FINALIZADO, atualizado.getEstado());
		assertEquals(EstadoProjeto.FINALIZADO, servico.obter(1).getEstado());
		assertEquals(EstadoProjeto.NAO_INICIADO, servico.obter(2).getEstado());

		String gravado = Files.readString(csv, StandardCharsets.UTF_8);
		assertTrue(gravado.contains("1,Portal do Cliente,Ana Souza,Carlos Lima,2026-02-01,FINALIZADO"));
	}

	@Test
	void atualizaProjetoNaoIniciadoParaAtivo() {
		Projeto atualizado = servico.atualizarEstado(2, EstadoProjeto.ATIVO);

		assertEquals(EstadoProjeto.ATIVO, atualizado.getEstado());
		assertEquals(EstadoProjeto.ATIVO, servico.obter(2).getEstado());
	}

	@Test
	void incluiProjetoComProximoIdENaoIniciado() {
		Projeto novo = new Projeto();
		novo.setNome("Novo Sistema");
		novo.setGp(new unifaj.projetos.modelo.GerenteProjeto(null, "Ana Souza", null, null));
		novo.setGf(new unifaj.projetos.modelo.GerenteFuncional(null, "Marina Alves", null, null, null));
		novo.setDataInicio(java.time.LocalDate.parse("2026-05-01"));

		Projeto salvo = servico.incluir(novo);

		assertEquals(4, salvo.getId());
		assertEquals(EstadoProjeto.NAO_INICIADO, salvo.getEstado());
		assertEquals(4, servico.lerTodos().size());
	}

	@Test
	void falhaAoAtualizarProjetoInexistente() {
		RecursoNaoEncontradoException erro = assertThrows(RecursoNaoEncontradoException.class,
				() -> servico.atualizarEstado(999, EstadoProjeto.FINALIZADO));
		assertTrue(erro.getMessage().contains("999"));
	}
}
