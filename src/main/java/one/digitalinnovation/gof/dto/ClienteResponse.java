package one.digitalinnovation.gof.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import one.digitalinnovation.gof.model.Cliente;

@Schema(description = "Representação de cliente com endereço resolvido")
public record ClienteResponse(
		@Schema(description = "Identificador único do cliente", example = "1")
		Long id,
		@Schema(description = "Nome do cliente", example = "Yuri Cardoso")
		String nome,
		@Schema(description = "Endereço associado ao cliente")
		EnderecoResponse endereco
) {
	public static ClienteResponse from(Cliente cliente) {
		return new ClienteResponse(
				cliente.getId(),
				cliente.getNome(),
				EnderecoResponse.from(cliente.getEndereco())
		);
	}
}
