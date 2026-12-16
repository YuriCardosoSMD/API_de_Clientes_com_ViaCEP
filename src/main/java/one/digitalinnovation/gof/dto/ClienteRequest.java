package one.digitalinnovation.gof.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados de entrada para criação ou atualização de cliente")
public record ClienteRequest(
		@Schema(description = "Nome completo do cliente", example = "Yuri Cardoso", maxLength = 120)
		@NotBlank(message = "O nome é obrigatório")
		@Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
		String nome,

		@Schema(description = "CEP com 8 dígitos (com ou sem hífen)", example = "60440-900")
		@NotBlank(message = "O CEP é obrigatório")
		@Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "CEP deve estar no formato 00000000 ou 00000-000")
		String cep
) {
}
