package one.digitalinnovation.gof.exception;

public class CepProviderException extends RuntimeException {

	public CepProviderException(String message) {
		super(message);
	}

	public CepProviderException(String message, Throwable cause) {
		super(message, cause);
	}
}
