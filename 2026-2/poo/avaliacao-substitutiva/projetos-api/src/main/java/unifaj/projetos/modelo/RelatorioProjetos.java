package unifaj.projetos.modelo;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Relatório consolidado com as informações dos projetos. */
public class RelatorioProjetos extends Relatorio {

	private List<Projeto> projetos;

	public RelatorioProjetos() {
	}

	public RelatorioProjetos(String titulo, LocalDate dataGeracao, List<Projeto> projetos) {
		super(titulo, dataGeracao);
		this.projetos = projetos;
	}

	@Override
	public String gerar() {
		if (projetos == null || projetos.isEmpty()) {
			return "Nenhum projeto cadastrado.";
		}
		return "Relatório de Projetos - " + getTitulo() + "\n"
				+ projetos.stream()
						.map(p -> String.format("#%d %s | GP: %s | GF: %s | Início: %s | Estado: %s",
								p.getId(), p.getNome(),
								p.getGp() == null ? "-" : p.getGp().getNome(),
								p.getGf() == null ? "-" : p.getGf().getNome(),
								p.getDataInicio(), p.getEstado()))
						.collect(Collectors.joining("\n"));
	}

	public long contarPorEstado(EstadoProjeto estado) {
		if (projetos == null) {
			return 0;
		}
		return projetos.stream().filter(p -> p.getEstado() == estado).count();
	}

	public List<Projeto> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<Projeto> projetos) {
		this.projetos = projetos;
	}
}
