package unifaj.projetos.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import unifaj.projetos.exception.RecursoNaoEncontradoException;
import unifaj.projetos.exception.RegraDeNegocioException;
import unifaj.projetos.model.GerenteProjeto;

/** Testes do DAO JDBC de GerenteProjeto. */
@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:gpdb;DB_CLOSE_DELAY=-1",
		"spring.sql.init.mode=always"
})
class GerenteProjetoDaoTest {

	@Autowired
	private GerenteProjetoDao dao;

	@Test
	void listaGerentesDeProjetoDoDataSql() {
		List<GerenteProjeto> gerentes = dao.listar();

		assertTrue(gerentes.size() >= 2, "data.sql deve popular ao menos 2 gerentes de projeto");
		assertTrue(gerentes.stream().anyMatch(g -> "Ana Souza".equals(g.getNome())));
		assertTrue(gerentes.stream().anyMatch(g -> g.getPortfolio() != null));
	}

	@Test
	void incluiAtualizaEExcluiGerenteProjeto() {
		GerenteProjeto novo = novoGerente("Gerente DAO", "Portfólio DAO");

		GerenteProjeto salvo = dao.incluir(novo);
		assertTrue(salvo.getId() >= 100);
		assertEquals("Gerente DAO", salvo.getNome());
		assertEquals("Portfólio DAO", salvo.getPortfolio());

		GerenteProjeto encontrado = dao.obter(salvo.getId());
		assertEquals("Gerente DAO", encontrado.getNome());

		encontrado.setNome("Gerente DAO alterado");
		encontrado.setEmail("alterado@empresa.com");
		encontrado.setPortfolio("Portfólio alterado");
		GerenteProjeto atualizado = dao.atualizar(salvo.getId(), encontrado);
		assertEquals("Gerente DAO alterado", atualizado.getNome());
		assertEquals("alterado@empresa.com", atualizado.getEmail());
		assertEquals("Portfólio alterado", atualizado.getPortfolio());

		dao.excluir(salvo.getId());
		assertThrows(RecursoNaoEncontradoException.class, () -> dao.obter(salvo.getId()));
	}

	@Test
	void validaGerenteProjetoComNomeVazio() {
		GerenteProjeto invalido = novoGerente(" ", "Portfólio");

		RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class,
				() -> dao.incluir(invalido));
		assertTrue(erro.getMessage().contains("Nome"));
	}

	@Test
	void naoExcluiGerenteVinculadoAProjeto() {
		RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class,
				() -> dao.excluir(1));

		assertTrue(erro.getMessage().contains("vinculado"));
		assertEquals("Ana Souza", dao.obter(1).getNome());
	}

	@Test
	void falhaAoObterGerenteInexistente() {
		assertThrows(RecursoNaoEncontradoException.class, () -> dao.obter(9999));
	}

	@Test
	void falhaAoAtualizarGerenteInexistente() {
		GerenteProjeto dados = novoGerente("Gerente inexistente", "Portfólio");
		dados.setEmail("inexistente@empresa.com");

		assertThrows(RecursoNaoEncontradoException.class, () -> dao.atualizar(9999, dados));
	}

	private GerenteProjeto novoGerente(String nome, String portfolio) {
		GerenteProjeto gp = new GerenteProjeto();
		gp.setNome(nome);
		gp.setEmail("gerente.dao@empresa.com");
		gp.setPortfolio(portfolio);
		return gp;
	}
}
