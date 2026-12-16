package one.digitalinnovation.gof.service;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import one.digitalinnovation.gof.exception.CepNotFoundException;
import one.digitalinnovation.gof.exception.CepProviderException;
import one.digitalinnovation.gof.model.Endereco;

@SpringBootTest
class CepProviderIntegrationTest {

	@RegisterExtension
	static WireMockExtension wireMock = WireMockExtension.newInstance()
			.options(wireMockConfig().dynamicPort())
			.build();

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("viacep.url", () -> wireMock.baseUrl() + "/viacep");
		registry.add("brasilapi.url", () -> wireMock.baseUrl() + "/brasilapi");
		registry.add("spring.cloud.openfeign.client.config.viacep.readTimeout", () -> "500");
		registry.add("spring.cloud.openfeign.client.config.brasilapi.readTimeout", () -> "500");
	}

	@Autowired
	private CepProviderChain cepProviderChain;

	@Test
	void deveConsultarViaCepComSucesso() {
		wireMock.stubFor(get(urlEqualTo("/viacep/60440900/json/"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody("""
								{
								  "cep": "60440-900",
								  "logradouro": "Avenida da Universidade",
								  "complemento": "",
								  "bairro": "Benfica",
								  "localidade": "Fortaleza",
								  "uf": "CE",
								  "ibge": "2304400",
								  "gia": "",
								  "ddd": "85",
								  "siafi": "1389"
								}
								""")));

		Endereco endereco = cepProviderChain.buscar("60440900");

		assertEquals("60440900", endereco.getCep());
		assertEquals("Fortaleza", endereco.getLocalidade());
		wireMock.verify(0, getRequestedFor(urlEqualTo("/brasilapi/60440900")));
	}

	@Test
	void deveLancarCepNotFoundQuandoViaCepRetornarErroTrueEBrasilApi404() {
		wireMock.stubFor(get(urlEqualTo("/viacep/99999999/json/"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody("{\"erro\": true}")));
		wireMock.stubFor(get(urlEqualTo("/brasilapi/99999999"))
				.willReturn(aResponse().withStatus(404)));

		assertThrows(CepNotFoundException.class, () -> cepProviderChain.buscar("99999999"));
	}

	@Test
	void deveFazerFallbackParaBrasilApiQuandoViaCepRetornar500() {
		wireMock.stubFor(get(urlEqualTo("/viacep/01001000/json/"))
				.willReturn(aResponse().withStatus(500)));
		wireMock.stubFor(get(urlEqualTo("/brasilapi/01001000"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody("""
								{
								  "cep": "01001000",
								  "state": "SP",
								  "city": "São Paulo",
								  "neighborhood": "Sé",
								  "street": "Praça da Sé"
								}
								""")));

		Endereco endereco = cepProviderChain.buscar("01001000");

		assertEquals("01001000", endereco.getCep());
		assertEquals("São Paulo", endereco.getLocalidade());
		assertEquals("SP", endereco.getUf());
	}

	@Test
	void deveFazerFallbackParaBrasilApiQuandoViaCepDerTimeout() {
		wireMock.stubFor(get(urlEqualTo("/viacep/30130010/json/"))
				.willReturn(aResponse()
						.withFixedDelay(1000)
						.withHeader("Content-Type", "application/json")
						.withBody("{}")));
		wireMock.stubFor(get(urlEqualTo("/brasilapi/30130010"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody("""
								{
								  "cep": "30130010",
								  "state": "MG",
								  "city": "Belo Horizonte",
								  "neighborhood": "Centro",
								  "street": "Praça Sete de Setembro"
								}
								""")));

		Endereco endereco = cepProviderChain.buscar("30130010");

		assertEquals("30130010", endereco.getCep());
		assertEquals("Belo Horizonte", endereco.getLocalidade());
	}

	@Test
	void deveLancarCepProviderExceptionQuandoTodosOsProvedoresFalharem() {
		wireMock.stubFor(get(urlEqualTo("/viacep/20040020/json/"))
				.willReturn(aResponse().withStatus(500)));
		wireMock.stubFor(get(urlEqualTo("/brasilapi/20040020"))
				.willReturn(aResponse().withStatus(503)));

		assertThrows(CepProviderException.class, () -> cepProviderChain.buscar("20040020"));
	}
}
