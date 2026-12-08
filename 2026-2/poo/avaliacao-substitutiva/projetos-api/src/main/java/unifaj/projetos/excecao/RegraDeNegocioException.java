package unifaj.projetos.excecao;

/** Lançada quando os dados enviados não atendem às regras de negócio. */
public class RegraDeNegocioException extends RuntimeException {

	public RegraDeNegocioException(String mensagem) {
		super(mensagem);
	}
}
