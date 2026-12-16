package one.digitalinnovation.gof.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import one.digitalinnovation.gof.model.Endereco;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BrasilApiResponse(
		String cep,
		String state,
		String city,
		String neighborhood,
		String street
) {
	public Endereco toEndereco(String cepNormalizado) {
		Endereco endereco = new Endereco();
		endereco.setCep(cepNormalizado);
		endereco.setLogradouro(street);
		endereco.setBairro(neighborhood);
		endereco.setLocalidade(city);
		endereco.setUf(state);
		return endereco;
	}
}
