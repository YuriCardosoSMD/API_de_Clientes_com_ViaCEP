package one.digitalinnovation.gof.controller;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import one.digitalinnovation.gof.dto.EnderecoResponse;
import one.digitalinnovation.gof.service.EnderecoResolver;

@RestController
@RequestMapping("/enderecos")
@Validated
@Tag(name = "Endereços", description = "Consulta e pré-visualização de endereço por CEP")
public class EnderecoRestController {

	private static final String EXEMPLO_400 = """
			{
			  "type": "about:blank",
			  "title": "Erro de validação",
			  "status": 400,
			  "detail": "Um ou mais parâmetros estão inválidos.",
			  "instance": "/enderecos/123",
			  "timestamp": "2026-12-16T18:00:00Z",
			  "campos": {
			    "cep": "CEP deve estar no formato 00000000 ou 00000-000"
			  }
			}
			""";

	private static final String EXEMPLO_404 = """
			{
			  "type": "about:blank",
			  "title": "CEP não encontrado",
			  "status": 404,
			  "detail": "CEP não encontrado na base do ViaCEP: 99999999",
			  "instance": "/enderecos/99999999",
			  "timestamp": "2026-12-16T18:00:00Z"
			}
			""";

	private static final String EXEMPLO_502 = """
			{
			  "type": "about:blank",
			  "title": "Erro na integração com provedores de CEP",
			  "status": 502,
			  "detail": "Falha ao consultar o CEP na BrasilAPI: 60440900",
			  "instance": "/enderecos/60440900",
			  "timestamp": "2026-12-16T18:00:00Z"
			}
			""";

	private final EnderecoResolver enderecoResolver;

	public EnderecoRestController(EnderecoResolver enderecoResolver) {
		this.enderecoResolver = enderecoResolver;
	}

	@GetMapping("/{cep}")
	@Operation(summary = "Consultar endereço por CEP", description = "Consulta o endereço no cache local ou na cadeia de provedores (ViaCEP -> BrasilAPI) para pré-visualização.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Endereço encontrado"),
			@ApiResponse(responseCode = "400", description = "CEP com formato inválido",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_400))),
			@ApiResponse(responseCode = "404", description = "CEP não encontrado em nenhum provedor",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_404))),
			@ApiResponse(responseCode = "502", description = "Falha na integração com os provedores de CEP",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_502)))
	})
	public ResponseEntity<EnderecoResponse> buscarPorCep(
			@PathVariable
			@Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "CEP deve estar no formato 00000000 ou 00000-000")
			String cep) {
		return ResponseEntity.ok(EnderecoResponse.from(enderecoResolver.resolver(cep)));
	}
}
