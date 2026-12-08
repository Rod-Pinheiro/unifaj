package unifaj.projetos.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import unifaj.projetos.excecao.RecursoNaoEncontradoException;
import unifaj.projetos.excecao.RegraDeNegocioException;
import unifaj.projetos.modelo.EstadoProjeto;
import unifaj.projetos.modelo.GerenteFuncional;
import unifaj.projetos.modelo.GerenteProjeto;
import unifaj.projetos.modelo.Projeto;

/** Questão 3 - testes do DAO JDBC de Projeto. */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:testedb;DB_CLOSE_DELAY=-1",
		"spring.sql.init.mode=always"
})
class ProjetoDaoTest {

	@Autowired
	private ProjetoDao dao;

	@Test
	void listaProjetosIniciaisDoDataSql() {
		List<Projeto> projetos = dao.listar();

		assertTrue(projetos.size() >= 4, "data.sql deve popular ao menos 4 projetos");
		assertTrue(projetos.stream().anyMatch(p -> p.getNome().equals("Portal do Cliente")));
		assertTrue(projetos.get(0).getGp() != null);
		assertTrue(projetos.get(0).getGf() != null);
		assertTrue(projetos.get(0).getGf().getSetor() != null);
	}

	@Test
	void incluiListaAtualizaEstadoEExcluiProjeto() {
		Projeto novo = novoProjeto("Projeto DAO");

		Projeto salvo = dao.incluir(novo);
		assertTrue(salvo.getId() >= 100);
		assertEquals(EstadoProjeto.NAO_INICIADO, salvo.getEstado());
		assertEquals("Ana Souza", salvo.getGp().getNome());
		assertEquals("Marina Alves", salvo.getGf().getNome());

		Projeto encontrado = dao.obter(salvo.getId());
		assertEquals("Projeto DAO", encontrado.getNome());

		Projeto finalizado = dao.atualizarEstado(salvo.getId(), EstadoProjeto.FINALIZADO);
		assertEquals(EstadoProjeto.FINALIZADO, finalizado.getEstado());

		encontrado.setNome("Projeto DAO alterado");
		encontrado.setEstado(EstadoProjeto.ATIVO);
		Projeto atualizado = dao.atualizar(salvo.getId(), encontrado);
		assertEquals("Projeto DAO alterado", atualizado.getNome());
		assertEquals(EstadoProjeto.ATIVO, atualizado.getEstado());

		dao.excluir(salvo.getId());
		assertThrows(RecursoNaoEncontradoException.class, () -> dao.obter(salvo.getId()));
	}

	@Test
	void validaProjetoComNomeVazio() {
		Projeto invalido = novoProjeto(" ");

		RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class,
				() -> dao.incluir(invalido));
		assertTrue(erro.getMessage().contains("Nome"));
	}

	@Test
	void falhaAoObterProjetoInexistente() {
		assertThrows(RecursoNaoEncontradoException.class, () -> dao.obter(9999));
	}

	private Projeto novoProjeto(String nome) {
		Projeto p = new Projeto();
		p.setNome(nome);
		p.setGp(new GerenteProjeto(1, null, null, null));
		p.setGf(new GerenteFuncional(2, null, null, null, null));
		p.setDataInicio(LocalDate.parse("2026-06-01"));
		return p;
	}
}
