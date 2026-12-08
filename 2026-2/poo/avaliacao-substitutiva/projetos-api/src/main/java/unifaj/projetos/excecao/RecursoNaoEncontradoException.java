package unifaj.projetos.excecao;

/** Lançada quando um registro não é encontrado no banco. */
public class RecursoNaoEncontradoException extends RuntimeException {

	public RecursoNaoEncontradoException(String mensagem) {
		super(mensagem);
	}
}
