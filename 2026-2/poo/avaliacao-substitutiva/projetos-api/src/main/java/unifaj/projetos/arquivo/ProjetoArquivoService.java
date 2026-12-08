package unifaj.projetos.arquivo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import unifaj.projetos.excecao.RecursoNaoEncontradoException;
import unifaj.projetos.excecao.RegraDeNegocioException;
import unifaj.projetos.modelo.EstadoProjeto;
import unifaj.projetos.modelo.GerenteFuncional;
import unifaj.projetos.modelo.GerenteProjeto;
import unifaj.projetos.modelo.Projeto;

/**
 * Questão 2 (Arquivos): leitura e atualização de Projetos.csv sem banco de dados.
 * Formato: id,nome,gp,gf,dataInicio,estado
 */
public class ProjetoArquivoService {

	public static final String CABECALHO = "id,nome,gp,gf,dataInicio,estado";

	private final Path arquivo;

	public ProjetoArquivoService(Path arquivo) {
		this.arquivo = arquivo;
	}

	public ProjetoArquivoService() {
		this(Path.of("Projetos.csv"));
	}

	public Path getArquivo() {
		return arquivo;
	}

	/** Lê o arquivo e retorna todos os projetos. */
	public List<Projeto> lerTodos() {
		if (!Files.exists(arquivo)) {
			throw new RegraDeNegocioException("Arquivo não encontrado: " + arquivo.toAbsolutePath());
		}
		try {
			List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
			List<Projeto> projetos = new ArrayList<>();
			for (int i = 0; i < linhas.size(); i++) {
				String linha = linhas.get(i);
				if (i == 0 && linha.replace("\uFEFF", "").toLowerCase().startsWith("id,")) {
					continue; // cabeçalho
				}
				if (linha.isBlank()) {
					continue;
				}
				projetos.add(converter(linha, i + 1));
			}
			return projetos;
		} catch (IOException e) {
			throw new UncheckedIOException("Falha ao ler " + arquivo, e);
		}
	}

	public Projeto obter(int id) {
		return lerTodos().stream()
				.filter(p -> p.getId() != null && p.getId() == id)
				.findFirst()
				.orElseThrow(() -> new RecursoNaoEncontradoException(
						"Projeto com id " + id + " não encontrado em " + arquivo));
	}

	/**
	 * Atualiza o estado de um projeto (por exemplo, ATIVO ou FINALIZADO),
	 * gravando o arquivo novamente.
	 */
	public Projeto atualizarEstado(int id, EstadoProjeto novoEstado) {
		if (novoEstado == null) {
			throw new RegraDeNegocioException("Novo estado é obrigatório.");
		}
		List<Projeto> projetos = lerTodos();
		Projeto alvo = projetos.stream()
				.filter(p -> p.getId() != null && p.getId() == id)
				.findFirst()
				.orElseThrow(() -> new RecursoNaoEncontradoException(
						"Projeto com id " + id + " não encontrado em " + arquivo));
		alvo.setEstado(novoEstado);
		gravar(projetos);
		return alvo;
	}

	/** Atualiza todos os dados de um projeto existente. */
	public Projeto atualizar(int id, Projeto dados) {
		if (dados == null) {
			throw new RegraDeNegocioException("Dados do projeto são obrigatórios.");
		}
		List<Projeto> projetos = lerTodos();
		Projeto alvo = projetos.stream()
				.filter(p -> p.getId() != null && p.getId() == id)
				.findFirst()
				.orElseThrow(() -> new RecursoNaoEncontradoException(
						"Projeto com id " + id + " não encontrado em " + arquivo));
		alvo.setNome(dados.getNome());
		if (dados.getGp() != null) {
			alvo.setGp(dados.getGp());
		}
		if (dados.getGf() != null) {
			alvo.setGf(dados.getGf());
		}
		if (dados.getDataInicio() != null) {
			alvo.setDataInicio(dados.getDataInicio());
		}
		if (dados.getEstado() != null) {
			alvo.setEstado(dados.getEstado());
		}
		gravar(projetos);
		return alvo;
	}

	/** Inclui um projeto no final do arquivo, gerando o próximo id. */
	public Projeto incluir(Projeto novo) {
		if (novo == null || novo.getNome() == null || novo.getNome().isBlank()) {
			throw new RegraDeNegocioException("Nome do projeto é obrigatório.");
		}
		List<Projeto> projetos = lerTodos();
		int proximoId = projetos.stream()
				.map(Projeto::getId)
				.filter(id -> id != null)
				.mapToInt(Integer::intValue)
				.max()
				.orElse(0) + 1;
		novo.setId(proximoId);
		if (novo.getEstado() == null) {
			novo.setEstado(EstadoProjeto.NAO_INICIADO);
		}
		projetos.add(novo);
		gravar(projetos);
		return novo;
	}

	/** Grava todos os projetos, preservando o cabeçalho. */
	public void gravar(List<Projeto> projetos) {
		StringBuilder conteudo = new StringBuilder(CABECALHO).append(System.lineSeparator());
		for (Projeto p : projetos) {
			conteudo.append(formatar(p)).append(System.lineSeparator());
		}
		try {
			Path pai = arquivo.toAbsolutePath().getParent();
			if (pai != null) {
				Files.createDirectories(pai);
			}
			Files.writeString(arquivo, conteudo.toString(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new UncheckedIOException("Falha ao gravar " + arquivo, e);
		}
	}

	private Projeto converter(String linha, int numeroLinha) {
		List<String> campos = dividir(linha);
		if (campos.size() < 6) {
			throw new RegraDeNegocioException(
					"Linha " + numeroLinha + " inválida: esperados 6 campos (id,nome,gp,gf,dataInicio,estado).");
		}
		try {
			Projeto p = new Projeto();
			p.setId(Integer.parseInt(campos.get(0).trim()));
			p.setNome(campos.get(1).trim());
			p.setGp(new GerenteProjeto(null, campos.get(2).trim(), null, null));
			p.setGf(new GerenteFuncional(null, campos.get(3).trim(), null, null, null));
			p.setDataInicio(LocalDate.parse(campos.get(4).trim()));
			p.setEstado(EstadoProjeto.fromValor(campos.get(5)));
			return p;
		} catch (NumberFormatException | DateTimeParseException ex) {
			throw new RegraDeNegocioException("Linha " + numeroLinha + " inválida: " + ex.getMessage());
		}
	}

	private String formatar(Projeto p) {
		return String.join(",",
				String.valueOf(p.getId()),
				escapar(p.getNome()),
				escapar(p.getGp() == null ? "" : p.getGp().getNome()),
				escapar(p.getGf() == null ? "" : p.getGf().getNome()),
				p.getDataInicio() == null ? "" : p.getDataInicio().toString(),
				p.getEstado() == null ? EstadoProjeto.NAO_INICIADO.name() : p.getEstado().name());
	}

	private String escapar(String valor) {
		if (valor == null) {
			return "";
		}
		if (valor.contains(",") || valor.contains("\"")) {
			return "\"" + valor.replace("\"", "\"\"") + "\"";
		}
		return valor;
	}

	private List<String> dividir(String linha) {
		List<String> campos = new ArrayList<>();
		StringBuilder atual = new StringBuilder();
		boolean entreAspas = false;
		for (int i = 0; i < linha.length(); i++) {
			char c = linha.charAt(i);
			if (c == '"') {
				if (entreAspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
					atual.append('"');
					i++;
				} else {
					entreAspas = !entreAspas;
				}
			} else if (c == ',' && !entreAspas) {
				campos.add(atual.toString());
				atual.setLength(0);
			} else {
				atual.append(c);
			}
		}
		campos.add(atual.toString());
		return campos;
	}
}
