package unifaj.projetos.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import unifaj.projetos.exception.RecursoNaoEncontradoException;
import unifaj.projetos.exception.RegraDeNegocioException;

/** Converte exceções em respostas JSON com o status HTTP adequado. */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ResponseEntity<Map<String, Object>> naoEncontrado(RecursoNaoEncontradoException ex) {
		return resposta(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler({ RegraDeNegocioException.class, IllegalArgumentException.class })
	public ResponseEntity<Map<String, Object>> regraDeNegocio(RuntimeException ex) {
		return resposta(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException ex) {
		return resposta(HttpStatus.BAD_REQUEST, "JSON inválido. Verifique os campos e os valores de estado.");
	}

	private ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String mensagem) {
		Map<String, Object> corpo = new LinkedHashMap<>();
		corpo.put("timestamp", LocalDateTime.now());
		corpo.put("status", status.value());
		corpo.put("erro", status.getReasonPhrase());
		corpo.put("mensagem", mensagem);
		return ResponseEntity.status(status).body(corpo);
	}
}
