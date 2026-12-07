package unifaj.db.pessoa;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PessoaController {

	@Autowired
	private PessoaDao dao;

	@GetMapping("/pessoa")
	public List<Pessoa> listar() throws Exception {
		return dao.listar();
	}

	@GetMapping("/pessoa/{id}")
	public Pessoa obter(@PathVariable int id) throws Exception {
		return dao.obter(id);
	}

	@PostMapping("/pessoa")
	public Pessoa incluir(@RequestBody Pessoa p) throws Exception {
		return dao.incluir(p);
	}

	@PutMapping("/pessoa/{id}")
	public Pessoa atualizar(@PathVariable int id, @RequestBody Pessoa p) throws Exception {
		return dao.atualizar(id, p);
	}

	@DeleteMapping("/pessoa/{id}")
	public boolean excluir(@PathVariable int id) throws Exception {
		return dao.excluir(id);
	}
}
