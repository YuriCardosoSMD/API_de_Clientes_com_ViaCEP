package one.digitalinnovation.gof.service;

import java.util.Optional;

import org.springframework.stereotype.Component;

import feign.FeignException;
import one.digitalinnovation.gof.dto.BrasilApiResponse;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

@Component
public class BrasilApiProvider implements CepProvider {

	private final BrasilApiService brasilApiService;

	public BrasilApiProvider(BrasilApiService brasilApiService) {
		this.brasilApiService = brasilApiService;
	}

	@Override
	public String nome() {
		return "brasilapi";
	}

	@Override
	public Optional<Endereco> buscar(String cep) {
		BrasilApiResponse response;
		try {
			response = brasilApiService.consultarCep(cep);
		} catch (FeignException.NotFound ex) {
			return Optional.empty();
		} catch (FeignException ex) {
			throw new CepProviderException("Falha ao consultar o CEP na BrasilAPI: " + cep, ex);
		}

		if (response == null || response.cep() == null || response.cep().isBlank()) {
			return Optional.empty();
		}

		return Optional.of(response.toEndereco(cep));
	}
}
