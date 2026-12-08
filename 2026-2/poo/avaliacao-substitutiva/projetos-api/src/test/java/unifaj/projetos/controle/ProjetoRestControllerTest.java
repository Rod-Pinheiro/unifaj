package unifaj.projetos.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Questão 4 - testes da interface REST de Projeto. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:testrestdb;DB_CLOSE_DELAY=-1",
		"spring.sql.init.mode=always"
})
class ProjetoRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void fluxoRestCompletoIncluirListarAlterarFinalizarEExcluir() throws Exception {
		String novoProjeto = """
				{
				  "nome": "Projeto REST",
				  "gp": { "id": 1 },
				  "gf": { "id": 2 },
				  "dataInicio": "2026-04-01",
				  "estado": "NAO_INICIADO"
				}
				""";

		MvcResult criado = mockMvc.perform(post("/projeto")
						.contentType(MediaType.APPLICATION_JSON)
						.content(novoProjeto))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nome").value("Projeto REST"))
				.andExpect(jsonPath("$.estado").value("NAO_INICIADO"))
				.andExpect(jsonPath("$.gp.nome").value("Ana Souza"))
				.andExpect(jsonPath("$.gf.nome").value("Marina Alves"))
				.andReturn();

		JsonNode corpo = objectMapper.readTree(criado.getResponse().getContentAsString());
		int id = corpo.get("id").asInt();
		assertTrue(id >= 100);

		mockMvc.perform(get("/projeto")).andExpect(status().isOk());
		mockMvc.perform(get("/projeto/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id));

		mockMvc.perform(patch("/projeto/{id}/estado", id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"FINALIZADO\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("FINALIZADO"));

		String alterado = """
				{
				  "nome": "Projeto REST alterado",
				  "gp": { "id": 2 },
				  "gf": { "id": 1 },
				  "dataInicio": "2026-04-15",
				  "estado": "ATIVO"
				}
				""";
		mockMvc.perform(put("/projeto/{id}", id)
						.contentType(MediaType.APPLICATION_JSON)
						.content(alterado))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Projeto REST alterado"))
				.andExpect(jsonPath("$.estado").value("ATIVO"))
				.andExpect(jsonPath("$.gp.nome").value("Bruno Costa"));

		mockMvc.perform(delete("/projeto/{id}", id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/projeto/{id}", id)).andExpect(status().isNotFound());
	}

	@Test
	void rejeitaProjetoInvalidoComStatus400() throws Exception {
		mockMvc.perform(post("/projeto")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"\",\"dataInicio\":\"2026-04-01\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").exists());
	}

	@Test
	void retorna404ParaProjetoInexistente() throws Exception {
		mockMvc.perform(get("/projeto/9999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void listaGerentesFuncionais() throws Exception {
		MvcResult resultado = mockMvc.perform(get("/gerente-funcional"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode lista = objectMapper.readTree(resultado.getResponse().getContentAsString());
		assertTrue(lista.size() >= 2);
		assertEquals("Carlos Lima", lista.get(0).get("nome").asText());
	}
}
