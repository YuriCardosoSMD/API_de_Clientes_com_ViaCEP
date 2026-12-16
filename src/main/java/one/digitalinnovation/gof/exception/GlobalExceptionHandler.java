package one.digitalinnovation.gof.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ClienteNotFoundException.class)
	public ProblemDetail handleClienteNotFound(ClienteNotFoundException ex) {
		return criarProblemDetail(HttpStatus.NOT_FOUND, "Cliente não encontrado", ex.getMessage());
	}

	@ExceptionHandler(CepNotFoundException.class)
	public ProblemDetail handleCepNotFound(CepNotFoundException ex) {
		return criarProblemDetail(HttpStatus.NOT_FOUND, "CEP não encontrado", ex.getMessage());
	}

	@ExceptionHandler(CepProviderException.class)
	public ProblemDetail handleCepProvider(CepProviderException ex) {
		return criarProblemDetail(HttpStatus.BAD_GATEWAY, "Erro na integração com provedores de CEP", ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> campos = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			campos.putIfAbsent(error.getField(), error.getDefaultMessage());
		}

		ProblemDetail problem = criarProblemDetail(
				HttpStatus.BAD_REQUEST,
				"Erro de validação",
				"Um ou mais campos estão inválidos."
		);
		problem.setProperty("campos", campos);
		return problem;
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
		Map<String, String> campos = new LinkedHashMap<>();
		for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
			String path = violation.getPropertyPath().toString();
			String campo = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
			campos.putIfAbsent(campo, violation.getMessage());
		}

		ProblemDetail problem = criarProblemDetail(
				HttpStatus.BAD_REQUEST,
				"Erro de validação",
				"Um ou mais parâmetros estão inválidos."
		);
		problem.setProperty("campos", campos);
		return problem;
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ProblemDetail handleMethodValidation(HandlerMethodValidationException ex) {
		Map<String, String> campos = new LinkedHashMap<>();
		ex.getAllValidationResults().forEach(result -> {
			String campo = result.getMethodParameter().getParameterName();
			result.getResolvableErrors().forEach(error ->
					campos.putIfAbsent(campo != null ? campo : "parametro", error.getDefaultMessage()));
		});

		ProblemDetail problem = criarProblemDetail(
				HttpStatus.BAD_REQUEST,
				"Erro de validação",
				"Um ou mais parâmetros estão inválidos."
		);
		problem.setProperty("campos", campos);
		return problem;
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		String detail = String.format("O parâmetro '%s' recebeu um valor inválido: '%s'.",
				ex.getName(), ex.getValue());
		return criarProblemDetail(HttpStatus.BAD_REQUEST, "Parâmetro inválido", detail);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException ex) {
		return criarProblemDetail(
				HttpStatus.BAD_REQUEST,
				"Requisição malformada",
				"O corpo da requisição JSON está ausente ou malformado."
		);
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleGenericException(Exception ex) {
		log.error("Erro inesperado ao processar requisição", ex);
		return criarProblemDetail(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Erro interno do servidor",
				"Ocorreu um erro inesperado. Tente novamente mais tarde."
		);
	}

	private ProblemDetail criarProblemDetail(HttpStatus status, String title, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setTitle(title);
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}
}
