package unifaj.projetos.modelo;

import java.time.LocalDate;

/** Classe base para os relatórios emitidos pela organização. */
public abstract class Relatorio {

	private String titulo;
	private LocalDate dataGeracao;

	protected Relatorio() {
	}

	protected Relatorio(String titulo, LocalDate dataGeracao) {
		this.titulo = titulo;
		this.dataGeracao = dataGeracao;
	}

	public abstract String gerar();

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public LocalDate getDataGeracao() {
		return dataGeracao;
	}

	public void setDataGeracao(LocalDate dataGeracao) {
		this.dataGeracao = dataGeracao;
	}
}
