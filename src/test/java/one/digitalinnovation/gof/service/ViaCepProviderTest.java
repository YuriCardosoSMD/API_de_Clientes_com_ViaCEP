package one.digitalinnovation.gof.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import feign.FeignException;
import one.digitalinnovation.gof.dto.ViaCepResponse;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

@ExtendWith(MockitoExtension.class)
class ViaCepProviderTest {

	@Mock
	private ViaCepService viaCepService;

	@InjectMocks
	private ViaCepProvider viaCepProvider;

	@Test
	void deveRetornarEnderecoQuandoViaCepEncontrar() {
		ViaCepResponse response = new ViaCepResponse(
				"60440-900", "Av. da Universidade", "", "Benfica",
				"Fortaleza", "CE", "2304400", "", "85", "1389", null);
		when(viaCepService.consultarCep("60440900")).thenReturn(response);

		Optional<Endereco> resultado = viaCepProvider.buscar("60440900");

		assertTrue(resultado.isPresent());
		assertEquals("60440900", resultado.get().getCep());
		assertEquals("Fortaleza", resultado.get().getLocalidade());
	}

	@Test
	void deveRetornarEmptyQuandoViaCepRetornarErroTrue() {
		ViaCepResponse response = new ViaCepResponse(
				null, null, null, null, null, null, null, null, null, null, true);
		when(viaCepService.consultarCep("99999999")).thenReturn(response);

		assertTrue(viaCepProvider.buscar("99999999").isEmpty());
	}

	@Test
	void deveLancarCepProviderExceptionQuandoFeignFalhar() {
		when(viaCepService.consultarCep("60440900")).thenThrow(FeignException.class);

		assertThrows(CepProviderException.class, () -> viaCepProvider.buscar("60440900"));
	}
}
