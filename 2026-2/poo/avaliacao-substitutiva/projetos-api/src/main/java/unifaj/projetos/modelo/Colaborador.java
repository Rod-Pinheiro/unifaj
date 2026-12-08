package unifaj.projetos.modelo;

/** Pessoa alocada em um ou mais projetos. */
public class Colaborador extends Pessoa {

	private String matricula;
	private int horasDisponiveis;

	public Colaborador() {
	}

	public Colaborador(Integer id, String nome, String email, String matricula, int horasDisponiveis) {
		super(id, nome, email);
		this.matricula = matricula;
		this.horasDisponiveis = horasDisponiveis;
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public int getHorasDisponiveis() {
		return horasDisponiveis;
	}

	public void setHorasDisponiveis(int horasDisponiveis) {
		this.horasDisponiveis = horasDisponiveis;
	}
}
