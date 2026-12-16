package one.digitalinnovation.gof.exception;

public class CepNotFoundException extends RuntimeException {

	public CepNotFoundException(String cep) {
		super("CEP não encontrado na base do ViaCEP: " + cep);
	}
}
