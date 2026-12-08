package unifaj.projetos.modelo;

/** Gerente funcional de pessoas (GF do enunciado). */
public class GerenteFuncional extends Pessoa {

	private String cargo;
	private Setor setor;

	public GerenteFuncional() {
	}

	public GerenteFuncional(Integer id, String nome, String email, String cargo, Setor setor) {
		super(id, nome, email);
		this.cargo = cargo;
		this.setor = setor;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public Setor getSetor() {
		return setor;
	}

	public void setSetor(Setor setor) {
		this.setor = setor;
	}
}
