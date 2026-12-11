package unifaj.projetos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import unifaj.projetos.model.GerenteProjeto;
import unifaj.projetos.persistence.GerenteProjetoDao;

/** CRUD REST de gerentes de projeto (GP). */
@RestController
@RequestMapping("/gerente-projeto")
public class GerenteProjetoController {

	private final GerenteProjetoDao dao;

	public GerenteProjetoController(GerenteProjetoDao dao) {
		this.dao = dao;
	}

	@GetMapping
	public List<GerenteProjeto> listar() {
		return dao.listar();
	}

	@GetMapping("/{id}")
	public GerenteProjeto obter(@PathVariable int id) {
		return dao.obter(id);
	}

	@PostMapping
	public ResponseEntity<GerenteProjeto> incluir(@RequestBody GerenteProjeto gp) {
		return ResponseEntity.status(HttpStatus.CREATED).body(dao.incluir(gp));
	}

	@PutMapping("/{id}")
	public GerenteProjeto atualizar(@PathVariable int id, @RequestBody GerenteProjeto gp) {
		return dao.atualizar(id, gp);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable int id) {
		dao.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
