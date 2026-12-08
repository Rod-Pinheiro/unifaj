package unifaj.projetos.modelo;

/** Gerente responsável pelo projeto (GP do enunciado). */
public class GerenteProjeto extends Pessoa {

	private String portfolio;

	public GerenteProjeto() {
	}

	public GerenteProjeto(Integer id, String nome, String email, String portfolio) {
		super(id, nome, email);
		this.portfolio = portfolio;
	}

	public String getPortfolio() {
		return portfolio;
	}

	public void setPortfolio(String portfolio) {
		this.portfolio = portfolio;
	}
}
