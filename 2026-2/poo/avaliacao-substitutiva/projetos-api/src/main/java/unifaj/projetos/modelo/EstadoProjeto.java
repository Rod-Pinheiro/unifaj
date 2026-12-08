package unifaj.projetos.modelo;

import java.text.Normalizer;

/**
 * Estados possíveis de um projeto, conforme o enunciado:
 * não iniciado, ativo, cancelado ou finalizado.
 */
public enum EstadoProjeto {

	NAO_INICIADO("Não iniciado"),
	ATIVO("Ativo"),
	CANCELADO("Cancelado"),
	FINALIZADO("Finalizado");

	private final String rotulo;

	EstadoProjeto(String rotulo) {
		this.rotulo = rotulo;
	}

	public String getRotulo() {
		return rotulo;
	}

	/**
	 * Aceita tanto o nome do enum (FINALIZADO) quanto o rótulo
	 * ("Finalizado", "Não iniciado", "não-iniciado", etc.).
	 */
	public static EstadoProjeto fromValor(String valor) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException("Estado do projeto é obrigatório.");
		}
		String normalizado = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "")
				.replace('-', '_')
				.replace(' ', '_')
				.toUpperCase();
		try {
			return EstadoProjeto.valueOf(normalizado);
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException(
					"Estado inválido: '" + valor + "'. Use NAO_INICIADO, ATIVO, CANCELADO ou FINALIZADO.");
		}
	}
}
