package one.digitalinnovation.gof.service;

import java.util.Optional;

import org.springframework.stereotype.Component;

import feign.FeignException;
import one.digitalinnovation.gof.dto.ViaCepResponse;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

@Component
public class ViaCepProvider implements CepProvider {

	private final ViaCepService viaCepService;

	public ViaCepProvider(ViaCepService viaCepService) {
		this.viaCepService = viaCepService;
	}

	@Override
	public String nome() {
		return "viacep";
	}

	@Override
	public Optional<Endereco> buscar(String cep) {
		ViaCepResponse response;
		try {
			response = viaCepService.consultarCep(cep);
		} catch (FeignException ex) {
			throw new CepProviderException("Falha ao consultar o CEP no ViaCEP: " + cep, ex);
		}

		if (response == null || Boolean.TRUE.equals(response.erro())
				|| response.cep() == null || response.cep().isBlank()) {
			return Optional.empty();
		}

		return Optional.of(response.toEndereco(cep));
	}
}
