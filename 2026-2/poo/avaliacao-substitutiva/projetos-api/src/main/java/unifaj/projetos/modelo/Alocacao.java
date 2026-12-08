package unifaj.projetos.modelo;

import java.time.LocalDate;

/** Associação entre um colaborador e um projeto, com horas semanais. */
public class Alocacao {

	private Integer id;
	private Projeto projeto;
	private Colaborador colaborador;
	private int horasSemanais;
	private LocalDate dataAlocacao;

	public Alocacao() {
	}

	public Alocacao(Integer id, Projeto projeto, Colaborador colaborador,
			int horasSemanais, LocalDate dataAlocacao) {
		this.id = id;
		this.projeto = projeto;
		this.colaborador = colaborador;
		this.horasSemanais = horasSemanais;
		this.dataAlocacao = dataAlocacao;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Projeto getProjeto() {
		return projeto;
	}

	public void setProjeto(Projeto projeto) {
		this.projeto = projeto;
	}

	public Colaborador getColaborador() {
		return colaborador;
	}

	public void setColaborador(Colaborador colaborador) {
		this.colaborador = colaborador;
	}

	public int getHorasSemanais() {
		return horasSemanais;
	}

	public void setHorasSemanais(int horasSemanais) {
		this.horasSemanais = horasSemanais;
	}

	public LocalDate getDataAlocacao() {
		return dataAlocacao;
	}

	public void setDataAlocacao(LocalDate dataAlocacao) {
		this.dataAlocacao = dataAlocacao;
	}
}
