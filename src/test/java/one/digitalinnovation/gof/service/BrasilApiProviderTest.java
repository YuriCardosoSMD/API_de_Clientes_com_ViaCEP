package one.digitalinnovation.gof.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import feign.FeignException;
import one.digitalinnovation.gof.dto.BrasilApiResponse;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

@ExtendWith(MockitoExtension.class)
class BrasilApiProviderTest {

	@Mock
	private BrasilApiService brasilApiService;

	@InjectMocks
	private BrasilApiProvider brasilApiProvider;

	@Test
	void deveRetornarEnderecoQuandoBrasilApiEncontrar() {
		BrasilApiResponse response = new BrasilApiResponse(
				"60440900", "CE", "Fortaleza", "Benfica", "Avenida da Universidade");
		when(brasilApiService.consultarCep("60440900")).thenReturn(response);

		Optional<Endereco> resultado = brasilApiProvider.buscar("60440900");

		assertTrue(resultado.isPresent());
		assertEquals("60440900", resultado.get().getCep());
		assertEquals("CE", resultado.get().getUf());
	}

	@Test
	void deveRetornarEmptyQuandoBrasilApiRetornar404() {
		when(brasilApiService.consultarCep("99999999"))
				.thenThrow(mock(FeignException.NotFound.class));

		assertTrue(brasilApiProvider.buscar("99999999").isEmpty());
	}

	@Test
	void deveLancarCepProviderExceptionQuandoBrasilApiRetornarErro500() {
		when(brasilApiService.consultarCep("60440900"))
				.thenThrow(mock(FeignException.InternalServerError.class));

		assertThrows(CepProviderException.class, () -> brasilApiProvider.buscar("60440900"));
	}
}
