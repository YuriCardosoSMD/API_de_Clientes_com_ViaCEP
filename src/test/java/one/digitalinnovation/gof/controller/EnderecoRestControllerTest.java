package one.digitalinnovation.gof.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import one.digitalinnovation.gof.exception.CepNotFoundException;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.service.EnderecoResolver;

@WebMvcTest(EnderecoRestController.class)
class EnderecoRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private EnderecoResolver enderecoResolver;

	@Test
	void deveRetornar200ComEnderecoValido() throws Exception {
		Endereco endereco = new Endereco();
		endereco.setCep("60440900");
		endereco.setLogradouro("Av. da Universidade");
		endereco.setBairro("Benfica");
		endereco.setLocalidade("Fortaleza");
		endereco.setUf("CE");
		endereco.setDdd("85");

		when(enderecoResolver.resolver("60440-900")).thenReturn(endereco);

		mockMvc.perform(get("/enderecos/60440-900"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cep").value("60440900"))
				.andExpect(jsonPath("$.localidade").value("Fortaleza"))
				.andExpect(jsonPath("$.uf").value("CE"));
	}

	@Test
	void deveRetornar400QuandoCepForInvalido() throws Exception {
		mockMvc.perform(get("/enderecos/123"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Erro de validação"))
				.andExpect(jsonPath("$.timestamp").exists())
				.andExpect(jsonPath("$.campos.cep").exists());
	}

	@Test
	void deveRetornar404QuandoCepNaoForEncontrado() throws Exception {
		when(enderecoResolver.resolver("99999999")).thenThrow(new CepNotFoundException("99999999"));

		mockMvc.perform(get("/enderecos/99999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("CEP não encontrado"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void deveRetornar502QuandoProvedoresFalharem() throws Exception {
		when(enderecoResolver.resolver("60440900")).thenThrow(new CepProviderException("Indisponível"));

		mockMvc.perform(get("/enderecos/60440900"))
				.andExpect(status().isBadGateway())
				.andExpect(jsonPath("$.title").value("Erro na integração com provedores de CEP"))
				.andExpect(jsonPath("$.timestamp").exists());
	}
}
