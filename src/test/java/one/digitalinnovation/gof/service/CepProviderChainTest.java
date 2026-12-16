package one.digitalinnovation.gof.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import one.digitalinnovation.gof.exception.CepNotFoundException;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

class CepProviderChainTest {

	@Test
	void deveUsarPrimeiroProvedorSemChamarSegundoQuandoSucesso() {
		CepProvider viaCep = mockProvider("viacep");
		CepProvider brasilApi = mockProvider("brasilapi");
		Endereco endereco = criarEndereco("60440900");

		when(viaCep.buscar("60440900")).thenReturn(Optional.of(endereco));

		CepProviderChain chain = new CepProviderChain(List.of(viaCep, brasilApi), List.of("viacep", "brasilapi"));
		Endereco resultado = chain.buscar("60440900");

		assertEquals("60440900", resultado.getCep());
		verify(brasilApi, never()).buscar("60440900");
	}

	@Test
	void deveFazerFallbackParaSegundoProvedorQuandoPrimeiroFalhar() {
		CepProvider viaCep = mockProvider("viacep");
		CepProvider brasilApi = mockProvider("brasilapi");
		Endereco endereco = criarEndereco("60440900");

		when(viaCep.buscar("60440900")).thenThrow(new CepProviderException("Timeout"));
		when(brasilApi.buscar("60440900")).thenReturn(Optional.of(endereco));

		CepProviderChain chain = new CepProviderChain(List.of(viaCep, brasilApi), List.of("viacep", "brasilapi"));
		Endereco resultado = chain.buscar("60440900");

		assertEquals("60440900", resultado.getCep());
	}

	@Test
	void deveLancarCepNotFoundExceptionQuandoTodosRetornaremEmpty() {
		CepProvider viaCep = mockProvider("viacep");
		CepProvider brasilApi = mockProvider("brasilapi");

		when(viaCep.buscar("99999999")).thenReturn(Optional.empty());
		when(brasilApi.buscar("99999999")).thenReturn(Optional.empty());

		CepProviderChain chain = new CepProviderChain(List.of(viaCep, brasilApi), List.of("viacep", "brasilapi"));

		assertThrows(CepNotFoundException.class, () -> chain.buscar("99999999"));
	}

	@Test
	void deveLancarCepProviderExceptionQuandoTodosFalharem() {
		CepProvider viaCep = mockProvider("viacep");
		CepProvider brasilApi = mockProvider("brasilapi");

		when(viaCep.buscar("60440900")).thenThrow(new CepProviderException("Erro 1"));
		when(brasilApi.buscar("60440900")).thenThrow(new CepProviderException("Erro 2"));

		CepProviderChain chain = new CepProviderChain(List.of(viaCep, brasilApi), List.of("viacep", "brasilapi"));

		assertThrows(CepProviderException.class, () -> chain.buscar("60440900"));
	}

	private CepProvider mockProvider(String nome) {
		CepProvider provider = mock(CepProvider.class);
		when(provider.nome()).thenReturn(nome);
		return provider;
	}

	private Endereco criarEndereco(String cep) {
		Endereco endereco = new Endereco();
		endereco.setCep(cep);
		endereco.setLogradouro("Av. da Universidade");
		endereco.setLocalidade("Fortaleza");
		endereco.setUf("CE");
		return endereco;
	}
}
