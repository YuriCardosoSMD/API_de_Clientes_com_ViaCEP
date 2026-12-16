package one.digitalinnovation.gof.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import one.digitalinnovation.gof.model.Endereco;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ViaCepResponse(
		String cep,
		String logradouro,
		String complemento,
		String bairro,
		String localidade,
		String uf,
		String ibge,
		String gia,
		String ddd,
		String siafi,
		Boolean erro
) {
	public Endereco toEndereco(String cepNormalizado) {
		Endereco endereco = new Endereco();
		endereco.setCep(cepNormalizado);
		endereco.setLogradouro(logradouro);
		endereco.setComplemento(complemento);
		endereco.setBairro(bairro);
		endereco.setLocalidade(localidade);
		endereco.setUf(uf);
		endereco.setIbge(ibge);
		endereco.setGia(gia);
		endereco.setDdd(ddd);
		endereco.setSiafi(siafi);
		return endereco;
	}
}
