package one.digitalinnovation.gof.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import one.digitalinnovation.gof.exception.CepNotFoundException;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.EnderecoRepository;

@ExtendWith(MockitoExtension.class)
class EnderecoResolverTest {

	@Mock
	private EnderecoRepository enderecoRepository;

	@Mock
	private CepProviderChain cepProviderChain;

	@InjectMocks
	private EnderecoResolver enderecoResolver;

	@Test
	void deveRetornarEnderecoDoCacheSemChamarChain() {
		Endereco endereco = criarEndereco("60440900");
		when(enderecoRepository.findById("60440900")).thenReturn(Optional.of(endereco));

		Endereco resultado = enderecoResolver.resolver("60440-900");

		assertEquals("60440900", resultado.getCep());
		verify(cepProviderChain, never()).buscar(any());
		verify(enderecoRepository, never()).saveAndFlush(any());
	}

	@Test
	void deveConsultarChainESalvarEnderecoQuandoCacheMiss() {
		Endereco salvo = criarEndereco("60440900");

		when(enderecoRepository.findById("60440900")).thenReturn(Optional.empty());
		when(cepProviderChain.buscar("60440900")).thenReturn(salvo);
		when(enderecoRepository.saveAndFlush(salvo)).thenReturn(salvo);

		Endereco resultado = enderecoResolver.resolver("60440900");

		assertEquals("60440900", resultado.getCep());
		verify(enderecoRepository).saveAndFlush(salvo);
	}

	@Test
	void deveRecuperarDoBancoQuandoOcorrerCorridaDeCacheMissSimultaneo() {
		Endereco novo = criarEndereco("60440900");

		when(enderecoRepository.findById("60440900"))
				.thenReturn(Optional.empty())
				.thenReturn(Optional.of(novo));
		when(cepProviderChain.buscar("60440900")).thenReturn(novo);
		when(enderecoRepository.saveAndFlush(novo))
				.thenThrow(new DataIntegrityViolationException("Duplicate key"));

		Endereco resultado = enderecoResolver.resolver("60440900");

		assertEquals("60440900", resultado.getCep());
	}

	@Test
	void devePropagarCepNotFoundExceptionDaChain() {
		when(enderecoRepository.findById("99999999")).thenReturn(Optional.empty());
		when(cepProviderChain.buscar("99999999")).thenThrow(new CepNotFoundException("99999999"));

		assertThrows(CepNotFoundException.class, () -> enderecoResolver.resolver("99999999"));
		verify(enderecoRepository, never()).saveAndFlush(any());
	}

	@Test
	void devePropagarCepProviderExceptionDaChain() {
		when(enderecoRepository.findById("60440900")).thenReturn(Optional.empty());
		when(cepProviderChain.buscar("60440900")).thenThrow(new CepProviderException("Falha"));

		assertThrows(CepProviderException.class, () -> enderecoResolver.resolver("60440900"));
	}

	private Endereco criarEndereco(String cep) {
		Endereco endereco = new Endereco();
		endereco.setCep(cep);
		endereco.setLogradouro("Av. da Universidade");
		endereco.setBairro("Benfica");
		endereco.setLocalidade("Fortaleza");
		endereco.setUf("CE");
		return endereco;
	}
}
