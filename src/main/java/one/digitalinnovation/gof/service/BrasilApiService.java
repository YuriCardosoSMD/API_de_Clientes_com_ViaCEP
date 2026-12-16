package one.digitalinnovation.gof.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import one.digitalinnovation.gof.dto.BrasilApiResponse;

@FeignClient(name = "brasilapi", url = "${brasilapi.url:https://brasilapi.com.br/api/cep/v1}")
public interface BrasilApiService {

	@GetMapping("/{cep}")
	BrasilApiResponse consultarCep(@PathVariable("cep") String cep);
}
