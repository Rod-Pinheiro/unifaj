package unifaj.projetos.arquivo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import unifaj.projetos.modelo.EstadoProjeto;
import unifaj.projetos.modelo.Projeto;

/**
 * Demonstração de uso do ProjetoArquivoService:
 * 1) lê Projetos.csv e exibe todos os projetos;
 * 2) atualiza projetos para ATIVO/FINALIZADO e exibe o resultado.
 *
 * Uso: mvn -q compile exec:java -Dexec.args="Projetos.csv"
 */
public class ProjetosCsvDemo {

	public static void main(String[] args) throws Exception {
		Path arquivo = Path.of(args.length > 0 ? args[0] : "Projetos.csv");
		ProjetoArquivoService servico = new ProjetoArquivoService(arquivo);

		System.out.println("Arquivo CSV: " + arquivo);
		imprimir("LISTA INICIAL (todos os projetos)", servico.lerTodos());

		System.out.println("Atualizando o projeto 2 para FINALIZADO...");
		servico.atualizarEstado(2, EstadoProjeto.FINALIZADO);
		System.out.println("Atualizando o projeto 3 para ATIVO...");
		servico.atualizarEstado(3, EstadoProjeto.ATIVO);

		imprimir("LISTA APÓS A ATUALIZAÇÃO", servico.lerTodos());

		System.out.println("Conteúdo final de " + arquivo.getFileName() + ":");
		System.out.println(Files.readString(arquivo));
	}

	private static void imprimir(String titulo, List<Projeto> projetos) {
		System.out.println();
		System.out.println("=== " + titulo + " (" + projetos.size() + " projeto(s)) ===");
		System.out.printf("%-4s %-22s %-14s %-16s %-12s %s%n",
				"ID", "NOME", "GP", "GF", "INICIO", "ESTADO");
		for (Projeto p : projetos) {
			System.out.printf("%-4d %-22s %-14s %-16s %-12s %s%n",
					p.getId(),
					p.getNome(),
					p.getGp() == null ? "-" : p.getGp().getNome(),
					p.getGf() == null ? "-" : p.getGf().getNome(),
					p.getDataInicio(),
					p.getEstado());
		}
		System.out.println();
	}
}
