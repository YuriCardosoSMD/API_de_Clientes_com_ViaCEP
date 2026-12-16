package one.digitalinnovation.gof.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI customOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("API de Clientes com Consulta de CEP")
						.description("API REST em Spring Boot para cadastro de clientes com preenchimento automático de endereço via ViaCEP e fallback para BrasilAPI, aplicando Design Patterns (Singleton, Facade, Proxy e Strategy) e respostas de erro no padrão ProblemDetail (RFC 7807).")
						.version("1.0.0")
						.contact(new Contact()
								.name("Yuri Da Silva Cardoso")));
	}
}
