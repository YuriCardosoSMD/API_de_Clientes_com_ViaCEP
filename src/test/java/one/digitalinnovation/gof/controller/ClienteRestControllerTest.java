package one.digitalinnovation.gof.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.dto.EnderecoResponse;
import one.digitalinnovation.gof.exception.CepNotFoundException;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.exception.ClienteNotFoundException;
import one.digitalinnovation.gof.service.ClienteService;

@WebMvcTest(ClienteRestController.class)
class ClienteRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ClienteService clienteService;

	@Test
	void deveCriarClienteERetornar201ComLocation() throws Exception {
		ClienteResponse response = criarClienteResponse(1L, "Yuri Cardoso", "60440900");
		when(clienteService.inserir(any(ClienteRequest.class))).thenReturn(response);

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome": "Yuri Cardoso",
								  "cep": "60440900"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", endsWith("/clientes/1")))
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nome").value("Yuri Cardoso"))
				.andExpect(jsonPath("$.endereco.cep").value("60440900"));
	}

	@Test
	void deveRetornar400ComProblemDetailQuandoPayloadInvalido() throws Exception {
		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome": "",
								  "cep": "123"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Erro de validação"))
				.andExpect(jsonPath("$.timestamp").exists())
				.andExpect(jsonPath("$.campos.nome").exists())
				.andExpect(jsonPath("$.campos.cep").exists());
	}

	@Test
	void deveRetornar400QuandoNomeExceder120Caracteres() throws Exception {
		String nomeLongo = "A".repeat(121);
		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(String.format("""
								{
								  "nome": "%s",
								  "cep": "60440900"
								}
								""", nomeLongo)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Erro de validação"))
				.andExpect(jsonPath("$.campos.nome").exists())
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void deveRetornar200AoBuscarClienteExistente() throws Exception {
		when(clienteService.buscarPorId(1L))
				.thenReturn(criarClienteResponse(1L, "Yuri Cardoso", "60440900"));

		mockMvc.perform(get("/clientes/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nome").value("Yuri Cardoso"));
	}

	@Test
	void deveRetornar400QuandoIdTiverTipoInvalido() throws Exception {
		mockMvc.perform(get("/clientes/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Parâmetro inválido"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void deveRetornar500SemStackTraceQuandoOcorrerErroInesperado() throws Exception {
		when(clienteService.buscarTodos()).thenThrow(new RuntimeException("Erro interno sensível"));

		mockMvc.perform(get("/clientes"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.title").value("Erro interno do servidor"))
				.andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado. Tente novamente mais tarde."))
				.andExpect(jsonPath("$.timestamp").exists())
				.andExpect(content().string(not(containsString("Erro interno sensível"))));
	}

	@Test
	void deveRetornar404QuandoClienteNaoEncontrado() throws Exception {
		when(clienteService.buscarPorId(99L)).thenThrow(new ClienteNotFoundException(99L));

		mockMvc.perform(get("/clientes/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Cliente não encontrado"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void deveRetornar404QuandoCepNaoEncontrado() throws Exception {
		when(clienteService.inserir(any(ClienteRequest.class)))
				.thenThrow(new CepNotFoundException("99999999"));

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome": "Yuri Cardoso",
								  "cep": "99999999"
								}
								"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("CEP não encontrado"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void deveRetornar502QuandoFalharIntegracaoProvedoresCep() throws Exception {
		when(clienteService.inserir(any(ClienteRequest.class)))
				.thenThrow(new CepProviderException("Timeout", new RuntimeException()));

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome": "Yuri Cardoso",
								  "cep": "60440900"
								}
								"""))
				.andExpect(status().isBadGateway())
				.andExpect(jsonPath("$.title").value("Erro na integração com provedores de CEP"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void deveAtualizarClienteERetornar200() throws Exception {
		when(clienteService.atualizar(eq(1L), any(ClienteRequest.class)))
				.thenReturn(criarClienteResponse(1L, "Yuri Atualizado", "60440900"));

		mockMvc.perform(put("/clientes/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nome": "Yuri Atualizado",
								  "cep": "60440-900"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Yuri Atualizado"));
	}

	@Test
	void deveDeletarClienteERetornar204() throws Exception {
		doNothing().when(clienteService).deletar(1L);

		mockMvc.perform(delete("/clientes/1"))
				.andExpect(status().isNoContent());
	}

	private ClienteResponse criarClienteResponse(Long id, String nome, String cep) {
		EnderecoResponse endereco = new EnderecoResponse(
				cep, "Av. da Universidade", "", "Benfica",
				"Fortaleza", "CE", "2304400", "", "85", "1389");
		return new ClienteResponse(id, nome, endereco);
	}
}
