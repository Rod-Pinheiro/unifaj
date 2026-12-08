package unifaj.projetos.modelo;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Entidade central do domínio.
 * Informações exigidas: id, nome, gp, gf, data início e estado.
 */
public class Projeto {

	private Integer id;
	private String nome;
	private GerenteProjeto gp;
	private GerenteFuncional gf;
	private LocalDate dataInicio;
	private EstadoProjeto estado;

	public Projeto() {
	}

	public Projeto(Integer id, String nome, GerenteProjeto gp, GerenteFuncional gf,
			LocalDate dataInicio, EstadoProjeto estado) {
		this.id = id;
		this.nome = nome;
		this.gp = gp;
		this.gf = gf;
		this.dataInicio = dataInicio;
		this.estado = estado;
	}

	public void iniciar() {
		exigirEstadoNaoTerminal();
		this.estado = EstadoProjeto.ATIVO;
	}

	public void finalizar() {
		if (this.estado == EstadoProjeto.CANCELADO) {
			throw new IllegalStateException("Projeto cancelado não pode ser finalizado.");
		}
		this.estado = EstadoProjeto.FINALIZADO;
	}

	public void cancelar() {
		if (this.estado == EstadoProjeto.FINALIZADO) {
			throw new IllegalStateException("Projeto finalizado não pode ser cancelado.");
		}
		this.estado = EstadoProjeto.CANCELADO;
	}

	@JsonIgnore
	public boolean isAtivo() {
		return this.estado == EstadoProjeto.ATIVO;
	}

	@JsonIgnore
	public boolean isFinalizado() {
		return this.estado == EstadoProjeto.FINALIZADO;
	}

	private void exigirEstadoNaoTerminal() {
		if (this.estado == EstadoProjeto.FINALIZADO || this.estado == EstadoProjeto.CANCELADO) {
			throw new IllegalStateException("Projeto encerrado não pode ser iniciado.");
		}
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public GerenteProjeto getGp() {
		return gp;
	}

	public void setGp(GerenteProjeto gp) {
		this.gp = gp;
	}

	public GerenteFuncional getGf() {
		return gf;
	}

	public void setGf(GerenteFuncional gf) {
		this.gf = gf;
	}

	public LocalDate getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(LocalDate dataInicio) {
		this.dataInicio = dataInicio;
	}

	public EstadoProjeto getEstado() {
		return estado;
	}

	public void setEstado(EstadoProjeto estado) {
		this.estado = estado;
	}
}
