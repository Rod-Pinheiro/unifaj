package unifaj.projetos.controle;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import unifaj.projetos.modelo.EstadoProjeto;
import unifaj.projetos.modelo.Projeto;
import unifaj.projetos.persistencia.ProjetoDao;

/**
 * Interface REST de Projeto (Questão 4).
 *
 * GET    /projeto
 * GET    /projeto/{id}
 * POST   /projeto
 * PUT    /projeto/{id}
 * PATCH  /projeto/{id}/estado
 * DELETE /projeto/{id}
 */
@RestController
@RequestMapping("/projeto")
public class ProjetoController {

	private final ProjetoDao dao;

	public ProjetoController(ProjetoDao dao) {
		this.dao = dao;
	}

	@GetMapping
	public List<Projeto> listar() {
		return dao.listar();
	}

	@GetMapping("/{id}")
	public Projeto obter(@PathVariable int id) {
		return dao.obter(id);
	}

	@PostMapping
	public ResponseEntity<Projeto> incluir(@RequestBody Projeto projeto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(dao.incluir(projeto));
	}

	@PutMapping("/{id}")
	public Projeto atualizar(@PathVariable int id, @RequestBody Projeto projeto) {
		return dao.atualizar(id, projeto);
	}

	@PatchMapping("/{id}/estado")
	public Projeto atualizarEstado(@PathVariable int id, @RequestBody EstadoRequest requisicao) {
		EstadoProjeto estado = requisicao == null ? null : requisicao.estado();
		return dao.atualizarEstado(id, estado);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable int id) {
		dao.excluir(id);
		return ResponseEntity.noContent().build();
	}

	public record EstadoRequest(EstadoProjeto estado) {
	}
}
