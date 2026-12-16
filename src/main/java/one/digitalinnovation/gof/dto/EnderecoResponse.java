package one.digitalinnovation.gof.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import one.digitalinnovation.gof.model.Endereco;

@Schema(description = "Dados de endereço retornados pela API")
public record EnderecoResponse(
		@Schema(description = "CEP normalizado com 8 dígitos", example = "60440900")
		String cep,
		@Schema(description = "Logradouro", example = "Avenida da Universidade")
		String logradouro,
		@Schema(description = "Complemento", example = "")
		String complemento,
		@Schema(description = "Bairro", example = "Benfica")
		String bairro,
		@Schema(description = "Cidade / Localidade", example = "Fortaleza")
		String localidade,
		@Schema(description = "Unidade Federativa (UF)", example = "CE")
		String uf,
		@Schema(description = "Código IBGE do município", example = "2304400")
		String ibge,
		@Schema(description = "Código GIA", example = "")
		String gia,
		@Schema(description = "Código DDD", example = "85")
		String ddd,
		@Schema(description = "Código SIAFI", example = "1389")
		String siafi
) {
	public static EnderecoResponse from(Endereco endereco) {
		return new EnderecoResponse(
				endereco.getCep(),
				endereco.getLogradouro(),
				endereco.getComplemento(),
				endereco.getBairro(),
				endereco.getLocalidade(),
				endereco.getUf(),
				endereco.getIbge(),
				endereco.getGia(),
				endereco.getDdd(),
				endereco.getSiafi()
		);
	}
}
