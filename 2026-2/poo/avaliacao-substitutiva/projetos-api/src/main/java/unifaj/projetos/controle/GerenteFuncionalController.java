package unifaj.projetos.controle;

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

import unifaj.projetos.modelo.GerenteFuncional;
import unifaj.projetos.persistencia.GerenteFuncionalDao;

/** Interface REST do segundo agregado principal: GerenteFuncional. */
@RestController
@RequestMapping("/gerente-funcional")
public class GerenteFuncionalController {

	private final GerenteFuncionalDao dao;

	public GerenteFuncionalController(GerenteFuncionalDao dao) {
		this.dao = dao;
	}

	@GetMapping
	public List<GerenteFuncional> listar() {
		return dao.listar();
	}

	@GetMapping("/{id}")
	public GerenteFuncional obter(@PathVariable int id) {
		return dao.obter(id);
	}

	@PostMapping
	public ResponseEntity<GerenteFuncional> incluir(@RequestBody GerenteFuncional gf) {
		return ResponseEntity.status(HttpStatus.CREATED).body(dao.incluir(gf));
	}

	@PutMapping("/{id}")
	public GerenteFuncional atualizar(@PathVariable int id, @RequestBody GerenteFuncional gf) {
		return dao.atualizar(id, gf);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable int id) {
		dao.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
