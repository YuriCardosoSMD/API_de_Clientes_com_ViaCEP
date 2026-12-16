package one.digitalinnovation.gof.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.service.ClienteService;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Gerenciamento de clientes com preenchimento automático de endereço via CEP")
public class ClienteRestController {

	private static final String EXEMPLO_400 = """
			{
			  "type": "about:blank",
			  "title": "Erro de validação",
			  "status": 400,
			  "detail": "Um ou mais campos estão inválidos.",
			  "instance": "/clientes",
			  "timestamp": "2026-12-16T18:00:00Z",
			  "campos": {
			    "cep": "CEP deve estar no formato 00000000 ou 00000-000"
			  }
			}
			""";

	private static final String EXEMPLO_404 = """
			{
			  "type": "about:blank",
			  "title": "Cliente não encontrado",
			  "status": 404,
			  "detail": "Cliente não encontrado para o ID: 99",
			  "instance": "/clientes/99",
			  "timestamp": "2026-12-16T18:00:00Z"
			}
			""";

	private static final String EXEMPLO_502 = """
			{
			  "type": "about:blank",
			  "title": "Erro na integração com provedores de CEP",
			  "status": 502,
			  "detail": "Falha ao consultar o CEP na BrasilAPI: 60440900",
			  "instance": "/clientes",
			  "timestamp": "2026-12-16T18:00:00Z"
			}
			""";

	private final ClienteService clienteService;

	public ClienteRestController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	@GetMapping
	@Operation(summary = "Listar clientes", description = "Retorna todos os clientes cadastrados com seus respectivos endereços.")
	@ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
	public ResponseEntity<List<ClienteResponse>> buscarTodos() {
		return ResponseEntity.ok(clienteService.buscarTodos());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Buscar cliente por ID", description = "Retorna os dados de um cliente específico pelo identificador.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Cliente encontrado"),
			@ApiResponse(responseCode = "400", description = "ID com formato inválido",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_400))),
			@ApiResponse(responseCode = "404", description = "Cliente não encontrado",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_404)))
	})
	public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(clienteService.buscarPorId(id));
	}

	@PostMapping
	@Operation(summary = "Cadastrar cliente", description = "Cadastra um novo cliente resolvendo o endereço automaticamente pelo CEP (cache local + provedores).")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Cliente cadastrado com sucesso"),
			@ApiResponse(responseCode = "400", description = "Payload inválido",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_400))),
			@ApiResponse(responseCode = "404", description = "CEP não encontrado",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_404))),
			@ApiResponse(responseCode = "502", description = "Falha na integração com os provedores de CEP",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_502)))
	})
	public ResponseEntity<ClienteResponse> inserir(@Valid @RequestBody ClienteRequest request) {
		ClienteResponse criado = clienteService.inserir(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(criado.id())
				.toUri();
		return ResponseEntity.created(location).body(criado);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Atualizar cliente", description = "Atualiza o nome e recalcula/associa o endereço do cliente pelo CEP informado.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso"),
			@ApiResponse(responseCode = "400", description = "Payload ou ID inválido",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_400))),
			@ApiResponse(responseCode = "404", description = "Cliente ou CEP não encontrado",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_404))),
			@ApiResponse(responseCode = "502", description = "Falha na integração com os provedores de CEP",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_502)))
	})
	public ResponseEntity<ClienteResponse> atualizar(
			@PathVariable Long id,
			@Valid @RequestBody ClienteRequest request) {
		return ResponseEntity.ok(clienteService.atualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Excluir cliente", description = "Remove um cliente existente pelo identificador.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Cliente removido com sucesso"),
			@ApiResponse(responseCode = "400", description = "ID com formato inválido",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_400))),
			@ApiResponse(responseCode = "404", description = "Cliente não encontrado",
					content = @Content(mediaType = "application/problem+json",
							schema = @Schema(implementation = ProblemDetail.class),
							examples = @ExampleObject(value = EXEMPLO_404)))
	})
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		clienteService.deletar(id);
		return ResponseEntity.noContent().build();
	}
}
